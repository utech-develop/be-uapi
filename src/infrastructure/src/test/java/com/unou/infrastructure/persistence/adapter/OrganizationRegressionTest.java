package com.unou.infrastructure.persistence.adapter;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.exception.ScheduleConflictException;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.sql.SQLException;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "ORG_TEST_PORT", matches = "[0-9]{1,5}")
class OrganizationRegressionTest {
    private static final String URL = "jdbc:postgresql://127.0.0.1:" + System.getenv("ORG_TEST_PORT") + "/org_test";
    private static final String PASSWORD = System.getenv("ORG_TEST_PASSWORD");
    private static final OffsetDateTime START = OffsetDateTime.parse("2028-02-28T08:00:00+07:00");
    private final SingleConnectionDataSource source = new SingleConnectionDataSource(URL, "postgres", PASSWORD, true);
    private final JdbcClient db = JdbcClient.create(source);
    private final OrganizationStaffAdapter staff = new OrganizationStaffAdapter(db);
    private final OrganizationEvents events = new OrganizationEvents(db);
    private final OrganizationAttendanceAdapter attendance = new OrganizationAttendanceAdapter(db);
    private long user;
    private long company;
    private long employee;
    private long event;

    @BeforeAll
    static void migrate() {
        Flyway.configure().dataSource(URL, "postgres", PASSWORD)
                .locations("filesystem:../bootstrap/src/main/resources/db/migration").load().migrate();
    }

    private long number(String sql, Object... args) {
        return db.sql(sql).params(args).query(Long.class).single();
    }

    @BeforeEach
    void prepare() {
        source.setAutoCommit(false);
        user = number("insert into sys_user(full_name,phone) values ('Guide','0901111111') returning id");
        company = number("insert into org_company(slug,name,owner_user_id) values ('org-test','Org',?) returning id", user);
        employee = number("""
                insert into org_employee(company_id,user_id,code,full_name,phone,status)
                values (?,?,'G','Guide','0901111111','ACTIVE') returning id
                """, company, user);
        event = number("""
                insert into trv_event(company_id,owner_user_id,code,name,start_at,end_at,status)
                values (?,?,'TRIP','Trip',?,?,'ONGOING') returning id
                """, company, user, START, START.plusHours(2));
    }

    @AfterEach
    void rollback() throws SQLException {
        try (source) {
            source.getConnection().rollback();
        }
    }

    private long assign() {
        return staff.assign(company, new Assignment(employee, "EVENT", "Trip", START, START.plusHours(2), event, null)).id();
    }

    private long mark() {
        assign();
        long stop = number("insert into trv_event_stop(event_id,sort_order,name) values (?,1,'Stop') returning id", event);
        long guest = number("insert into trv_event_participant(event_id,full_name,ticket_code) values (?,'Guest','T') returning id", event);
        return number("""
                insert into trv_event_attendance(event_id,stop_id,participant_id,status,method,checked_at,checked_by)
                values (?,?,?,'PRESENT','MANUAL',?,?) returning id
                """, event, stop, guest, START, user);
    }

    @Test
    void reversingTourPreservesAppPunches() {
        long mark = mark();
        db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,check_in_at,check_out_at,mark,work_units)
                values (?,?,?,?,?,'X',1)
                """).params(company, employee, START.toLocalDate(), START, START.plusHours(9)).update();
        events.creditTour(mark);
        db.sql("update trv_event_attendance set status='ABSENT' where id=?").param(mark).update();
        events.recalculateTour(event, user, START.toInstant());
        assertEquals(1, number("""
                select count(*) from org_timesheet where employee_id=? and source='APP' and mark='X'
                and work_units=1 and check_in_at=? and check_out_at=?
                """, employee, START, START.plusHours(9)));
    }

    @Test
    void onlyOngoingTourWithinHalfOpenIntervalEarnsCredit() {
        long mark = mark();
        for (String status : new String[]{"DRAFT", "UPCOMING", "CANCELLED", "DONE"}) {
            db.sql("update trv_event set status=? where id=?").params(status, event).update();
            events.creditTour(mark);
        }
        db.sql("update trv_event set status='ONGOING' where id=?").param(event).update();
        for (var time : new OffsetDateTime[]{START.minusSeconds(1), START.plusHours(2)}) {
            db.sql("update trv_event_attendance set checked_at=? where id=?").params(time, mark).update();
            events.creditTour(mark);
        }
        assertEquals(0, number("select count(*) from org_timesheet where employee_id=?", employee));
        db.sql("update trv_event_attendance set checked_at=? where id=?").params(START, mark).update();
        events.creditTour(mark);
        assertEquals(1, number("select count(*) from org_timesheet where employee_id=? and mark='T'", employee));
    }

    @Test
    void cancellationProtectsOpenTasksAndRemovesFinalMembership() {
        long schedule = assign();
        long task = number("insert into trv_event_task(event_id,title,assignee_id) values (?,'Guide',?) returning id", event, employee);
        assertThrows(ScheduleConflictException.class, () -> staff.cancelSchedule(company, schedule));
        assertEquals(1, number("select count(*) from org_work_schedule where id=?", schedule));
        db.sql("update trv_event_task set status='DONE',done_at=now() where id=?").param(task).update();
        staff.cancelSchedule(company, schedule);
        assertEquals(0, number("select count(*) from trv_event_member where event_id=?", event));
        assertEquals(1, number("select count(*) from trv_event_task where id=? and status='DONE'", task));
    }

    @Test
    void rehireKeepsEmployeeIdentity() {
        staff.changeEmployee(company, employee, new ChangeEmployee("GUIDE", "LEFT", null, null));
        var invite = staff.invite(company, new Invite("NEW", "Guide", "0901111111", null, "GUIDE", null, null));
        assertEquals(employee, invite.employeeId());
        assertEquals(employee, staff.accept(company, new Acceptance(invite.token(), user)).id());
        assertEquals(1, number("select count(*) from org_employee where company_id=? and status='ACTIVE' and left_date is null", company));
    }

    @Test
    void onlyWholeShiftsBecomeLeaveSheets() {
        var request = attendance.request(company, employee, new LeaveForm("LEAVE", START.plusHours(1),
                START.plusDays(2).plusHours(1), "Leave"));
        attendance.review(company, request.id(), new Review(true, employee, null));
        assertEquals(1, number("select count(*) from org_work_schedule where leave_request_id=?", request.id()));
        assertEquals(1, number("select count(*) from org_timesheet where employee_id=?", employee));
        assertEquals(1, number("select count(*) from org_timesheet where leave_request_id=? and work_date=? and mark='P'",
                request.id(), START.plusDays(1).toLocalDate()));
    }
}
