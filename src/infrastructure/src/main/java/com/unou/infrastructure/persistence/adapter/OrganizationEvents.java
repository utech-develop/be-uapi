package com.unou.infrastructure.persistence.adapter;

import com.unou.application.exception.ApplicationException;
import com.unou.infrastructure.persistence.entity.travel.EventJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventAttendanceJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import java.time.ZoneOffset;

/** Participates in the transaction of the travel operation. */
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
