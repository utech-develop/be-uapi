package com.unou.bootstrap;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.exception.ScheduleConflictException;
import com.unou.application.port.in.OrganizationAttendanceUseCase;
import com.unou.application.port.in.OrganizationBillingUseCase;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import com.unou.application.port.in.OrganizationEventUseCase;
import com.unou.application.port.in.OrganizationStaffUseCase;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "ORG_TEST_PORT", matches = "[0-9]{1,5}")
class OrganizationRegressionTest {
    private static final OffsetDateTime START = OffsetDateTime.parse("2028-02-28T08:00:00+07:00");
    private static ConfigurableApplicationContext context;
    private PlatformTransactionManager transactions;
    private TransactionStatus transaction;
    private JdbcClient db;
    private OrganizationStaffUseCase staff;
    private OrganizationEventUseCase events;
    private OrganizationAttendanceUseCase attendance;
    private long user;
    private long company;
    private long employee;
    private long event;

    @BeforeAll
    static void start() {
        context = new SpringApplicationBuilder(UnouApplication.class).web(WebApplicationType.NONE)
                .run("--spring.profiles.active=local", "--spring.datasource.username=postgres",
                        "--spring.datasource.password=" + System.getenv("ORG_TEST_PASSWORD"),
                        "--spring.datasource.url=jdbc:postgresql://127.0.0.1:" + System.getenv("ORG_TEST_PORT") + "/org_test");
    }

    @AfterAll
    static void stop() {
        if (context != null) context.close();
    }

    private long number(String sql, Object... args) {
        return db.sql(sql).params(args).query(Long.class).single();
    }

    @BeforeEach
    void prepare() {
        transactions = context.getBean(PlatformTransactionManager.class);
        transaction = transactions.getTransaction(new DefaultTransactionDefinition());
        db = context.getBean(JdbcClient.class);
        staff = context.getBean(OrganizationStaffUseCase.class);
        events = context.getBean(OrganizationEventUseCase.class);
        attendance = context.getBean(OrganizationAttendanceUseCase.class);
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
    void rollback() {
        if (transaction != null) transactions.rollback(transaction);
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
    void companyReadModelsMatchPendingSubmission() {
        var companies = context.getBean(OrganizationCompanyUseCase.class);
        var document = companies.submitDocument(company,
                new DocumentForm("BUSINESS_REG", "https://example.org/doc", null, user));
        var profile = companies.profile(company);
        assertEquals("PENDING", profile.verifyStatus());
        assertEquals(profile, companies.pending(0, 10).getFirst());
        assertEquals(document.id(), companies.documents(company, 0, 10).getFirst().id());
        assertTrue(companies.documents(company, 1, 10).isEmpty());
    }

    @Test
    void planProjectionKeepsPricesAndExcludesPrivatePlans() {
        var billing = context.getBean(OrganizationBillingUseCase.class);
        long plan = number("insert into org_plan(code,name,price_month,price_year) values ('TEAM','Team',100,900) returning id");
        db.sql("insert into org_plan(code,name,is_public) values ('INTERNAL','Internal',false)").update();
        var plans = billing.plans(0, 10);
        assertEquals(1, plans.size());
        assertEquals(plan, plans.getFirst().id());
        assertEquals(100, plans.getFirst().priceMonth());
        assertEquals(900, plans.getFirst().priceYear());
        assertNull(plans.getFirst().maxEmployees());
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
