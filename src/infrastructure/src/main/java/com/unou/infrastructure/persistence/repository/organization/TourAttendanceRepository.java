package com.unou.infrastructure.persistence.repository.organization;

import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TourAttendanceRepository {
    private final JdbcClient db;

    public void recalculateTour(long employeeId, long userId, ZonedDateTime start) {
        db.sql("""
                with marks as (
                    select a.event_id,a.checked_at from trv_event_attendance a
                    join trv_event t on t.id=a.event_id
                    join org_employee e on e.company_id=t.company_id and e.id=? and e.user_id=a.checked_by
                    join trv_event_member m on m.event_id=t.id and m.user_id=e.user_id
                    where a.checked_by=? and a.checked_at>=? and a.checked_at<?
                      and t.kind='TOUR' and t.status in ('ONGOING','DONE') and a.status in ('PRESENT','LATE')
                      and a.checked_at>=t.start_at and a.checked_at<t.end_at
                ), refreshed as (
                    update org_timesheet set check_in_at=(select min(checked_at) from marks),
                        check_out_at=(select max(checked_at) from marks),
                        event_id=(select event_id from marks order by checked_at desc,event_id limit 1),updated_at=now()
                    where employee_id=? and work_date=? and source='TOUR_ATTENDANCE' and not locked
                      and exists(select 1 from marks) returning id
                )
                delete from org_timesheet where employee_id=? and work_date=? and source='TOUR_ATTENDANCE'
                  and not locked and not exists(select 1 from marks)
                """).params(employeeId, userId, start.toOffsetDateTime(), start.plusDays(1).toOffsetDateTime(),
                        employeeId, start.toLocalDate(), employeeId, start.toLocalDate()).update();
    }

    public void creditTour(long attendanceId) {
        db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,check_in_at,check_out_at,mark,
                                          work_units,source,event_id,created_by)
                select e.company_id,e.id,(a.checked_at at time zone 'Asia/Ho_Chi_Minh')::date,
                       a.checked_at,a.checked_at,'T',coalesce(p.tour_day_units,1),'TOUR_ATTENDANCE',t.id,a.checked_by
                  from trv_event_attendance a join trv_event t on t.id=a.event_id
                  join org_employee e on e.company_id=t.company_id and e.user_id=a.checked_by
                  left join org_attendance_policy p on p.company_id=e.company_id
                 where a.id=? and a.status in ('PRESENT','LATE') and t.kind='TOUR' and t.status='ONGOING' and e.status='ACTIVE'
                   and a.checked_at>=t.start_at and a.checked_at<t.end_at
                   and exists (select 1 from trv_event_member m where m.event_id=t.id and m.user_id=e.user_id)
                on conflict(employee_id,work_date) do update set
                    check_in_at=least(org_timesheet.check_in_at,excluded.check_in_at),
                    check_out_at=greatest(org_timesheet.check_out_at,excluded.check_out_at),
                    source=excluded.source,event_id=excluded.event_id,mark='T',work_units=excluded.work_units,updated_at=now()
                where not org_timesheet.locked and org_timesheet.source='TOUR_ATTENDANCE'
                """).param(attendanceId).update();
    }
}
