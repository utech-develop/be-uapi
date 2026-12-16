package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Assignment;
import com.unou.application.dto.result.OrganizationResults.AssignmentKey;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Leave;
import com.unou.application.dto.result.OrganizationResults.Schedule;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class WorkScheduleRepository {
    private final JdbcClient db;

    public boolean overlaps(long employeeId, OffsetDateTime start, OffsetDateTime end, Long sameEvent) {
        return db.sql("""
                select exists(select 1 from org_work_schedule where employee_id=?
                and period && tstzrange(?,?) and (?::bigint is null or event_id is distinct from ?))
                """).params(employeeId, start, end, sameEvent, sameEvent).query(Boolean.class).single();
    }

    public Id insertSchedule(long companyId, Assignment form) {
        return db.sql("""
                insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,event_id)
                values (:cid,:employeeId,:kind,:title,:startAt,:endAt,:eventId) returning id
                """)
                .param("employeeId", form.employeeId())
                .param("kind", form.kind())
                .param("title", form.title())
                .param("startAt", form.startAt())
                .param("endAt", form.endAt())
                .param("eventId", form.eventId()).param("cid", companyId).query(Id.class).single();
    }

    public List<Schedule> calendar(long companyId, Long employeeId, OffsetDateTime from, OffsetDateTime to, int page, int size) {
        if (employeeId != null) {
            return db.sql("""
                    select s.id,s.employee_id,e.full_name,s.kind,s.title,s.start_at,s.end_at,s.event_id,t.name event_name
                    from org_work_schedule s join org_employee e on e.id=s.employee_id
                    left join trv_event t on t.id=s.event_id
                    where s.company_id=? and s.employee_id=? and s.period && tstzrange(?,?)
                    order by s.start_at,s.id limit ? offset ?
                    """).params(companyId, employeeId, from, to, size, page * size).query(Schedule.class).list();
        }
        return db.sql("""
                select s.id,s.employee_id,e.full_name,s.kind,s.title,s.start_at,s.end_at,s.event_id,t.name event_name
                from (
                    select id,start_at from org_work_schedule
                    where company_id=? and start_at<? and end_at>?
                    order by start_at,id limit ? offset ?
                ) page
                join org_work_schedule s on s.id=page.id
                join org_employee e on e.id=s.employee_id
                left join trv_event t on t.id=s.event_id
                order by page.start_at,page.id
                """).params(companyId, to, from, size, page * size).query(Schedule.class).list();
    }

    public Optional<AssignmentKey> lockSchedule(long companyId, long id) {
        return db.sql("""
                select s.employee_id,s.event_id from org_work_schedule s
                join org_employee e on e.id=s.employee_id and e.company_id=s.company_id
                where s.company_id=? and s.id=? and s.kind<>'LEAVE' for update of e,s
                """).params(companyId, id).query(AssignmentKey.class).optional();
    }

    public void deleteSchedule(long companyId, long id) {
        db.sql("delete from org_work_schedule where company_id=? and id=?").params(companyId, id).update();
    }

    public void insertLeave(long companyId, Leave leave, long id) {
        db.sql("""
                insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,leave_request_id)
                values (?,?,'LEAVE','Nghỉ phép',?,?,?)
                """).params(companyId, leave.employeeId(), leave.fromAt(), leave.toAt(), id).update();
    }

    public void reserveEvent(long companyId, long employeeId, long eventId, String title, OffsetDateTime start, OffsetDateTime end) {
        db.sql("""
                insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,event_id)
                select ?,?,'EVENT',left(?,200),?,?,?
                 where not exists(select 1 from org_work_schedule where employee_id=? and event_id=?)
                """).params(companyId, employeeId, title, start, end, eventId,
                        employeeId, eventId).update();
    }
}
