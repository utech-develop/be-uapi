package com.unou.infrastructure.persistence.adapter;

import com.unou.application.exception.ApplicationException;
import com.unou.infrastructure.persistence.entity.travel.EventJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventAttendanceJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class OrganizationEvents {
    private final JdbcClient db;

    public void checkQuota(Long companyId, Long eventId) {
        if (companyId == null) return;
        db.sql("select id from org_company where id=? and status='ACTIVE' for update")
                .param(companyId).query(Long.class).optional()
                .orElseThrow(() -> new ApplicationException("Doanh nghiệp không hoạt động"));
        if (db.sql("""
                select exists(select 1 from org_subscription s join org_plan p on p.id=s.plan_id
                   where s.company_id=? and s.status in ('TRIAL','ACTIVE')
                   and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                   and case when ?::bigint is null then p.max_active_events <=
                       (select count(*) from trv_event where company_id=? and status in ('DRAFT','UPCOMING','ONGOING'))
                     else p.max_participants_per_event <=
                       (select count(*) from trv_event_participant where event_id=?) end)
                """).params(companyId, eventId, companyId, eventId).query(Boolean.class).single())
            throw new ApplicationException("Đã đạt hạn mức sự kiện hoặc người tham gia");
    }

    public void validateMember(Long companyId, Long userId, Long employeeId, Long roleId) {
        if (employeeId == null && roleId == null) return;
        if (companyId == null || !db.sql("""
                select (?::bigint is null or exists(
                    select 1 from org_employee where id=? and company_id=? and user_id=? and status='ACTIVE'))
                and (?::bigint is null or exists(
                    select 1 from org_event_role where id=? and company_id=?))
                """).params(employeeId, employeeId, companyId, userId, roleId, roleId, companyId)
                .query(Boolean.class).single())
            throw new ApplicationException("Nhân viên, tài khoản hoặc vai trò không thuộc doanh nghiệp của sự kiện");
    }

    public void schedule(EventJpaEntity event, Long employeeId) {
        if (employeeId == null) return;
        if (event.getCompanyId() == null) throw new ApplicationException("Sự kiện không thuộc doanh nghiệp");
        ScheduleGuard.lockEmployee(db, event.getCompanyId(), employeeId);
        var start = event.getStartAt().atOffset(ZoneOffset.UTC);
        var end = event.getEndAt().atOffset(ZoneOffset.UTC);
        if (!end.isAfter(start)) throw new ApplicationException("Khoảng thời gian sự kiện không hợp lệ");
        ScheduleGuard.checkOverlap(db, employeeId, start, end, event.getId());
        db.sql("""
                insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,event_id)
                select ?,?,'EVENT',left(?,200),?,?,?
                 where not exists(select 1 from org_work_schedule where employee_id=? and event_id=?)
                """).params(event.getCompanyId(), employeeId, event.getName(), start, end, event.getId(),
                        employeeId, event.getId()).update();
    }

    public void recalculateTour(Long eventId, Long userId, Instant checkedAt) {
        if (checkedAt == null || userId == null) return;
        var start = checkedAt.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDate()
                .atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"));
        var employee = db.sql("""
                select e.id from org_employee e join trv_event t on t.company_id=e.company_id
                where t.id=? and t.kind='TOUR' and e.user_id=? for update of e
                """).params(eventId, userId).query(Long.class).optional();
        if (employee.isEmpty()) return;
        db.sql("""
                with marks as (
                    select a.event_id,a.checked_at from trv_event_attendance a
                    join trv_event t on t.id=a.event_id
                    join org_employee e on e.company_id=t.company_id and e.id=? and e.user_id=a.checked_by
                    join trv_event_member m on m.event_id=t.id and m.user_id=e.user_id
                    where a.checked_by=? and a.checked_at>=? and a.checked_at<?
                      and t.kind='TOUR' and t.status<>'CANCELLED' and a.status in ('PRESENT','LATE')
                ), refreshed as (
                    update org_timesheet set check_in_at=(select min(checked_at) from marks),
                        check_out_at=(select max(checked_at) from marks),
                        event_id=(select event_id from marks order by checked_at desc,event_id limit 1),updated_at=now()
                    where employee_id=? and work_date=? and source='TOUR_ATTENDANCE' and not locked
                      and exists(select 1 from marks) returning id
                )
                delete from org_timesheet where employee_id=? and work_date=? and source='TOUR_ATTENDANCE'
                  and not locked and not exists(select 1 from marks)
                """).params(employee.get(), userId, start.toOffsetDateTime(), start.plusDays(1).toOffsetDateTime(),
                        employee.get(), start.toLocalDate(), employee.get(), start.toLocalDate()).update();
    }

    public void creditTour(EventAttendanceJpaEntity attendance) {
        if (!"PRESENT".equals(attendance.getStatus().name()) && !"LATE".equals(attendance.getStatus().name())) return;
        db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,check_in_at,check_out_at,mark,
                                          work_units,source,event_id,created_by)
                select e.company_id,e.id,(a.checked_at at time zone 'Asia/Ho_Chi_Minh')::date,
                       a.checked_at,a.checked_at,'T',coalesce(p.tour_day_units,1),'TOUR_ATTENDANCE',t.id,a.checked_by
                  from trv_event_attendance a join trv_event t on t.id=a.event_id
                  join org_employee e on e.company_id=t.company_id and e.user_id=a.checked_by
                  left join org_attendance_policy p on p.company_id=e.company_id
                 where a.id=? and t.kind='TOUR' and t.status <> 'CANCELLED' and e.status='ACTIVE'
                   and exists (select 1 from trv_event_member m where m.event_id=t.id and m.user_id=e.user_id)
                on conflict(employee_id,work_date) do update set
                    check_in_at=least(org_timesheet.check_in_at,excluded.check_in_at),
                    check_out_at=greatest(org_timesheet.check_out_at,excluded.check_out_at),
                    source=excluded.source,event_id=excluded.event_id,mark='T',work_units=excluded.work_units,updated_at=now()
                where not org_timesheet.locked and org_timesheet.source in ('APP','TOUR_ATTENDANCE')
                """).param(attendance.getId()).update();
    }
}
