package com.unou.infrastructure.persistence.adapter;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.out.OrganizationAttendancePort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.*;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.time.*;
import java.util.Arrays;
import com.unou.domain.service.Workday;
import static com.unou.infrastructure.persistence.adapter.ScheduleGuard.*;

@Component
@RequiredArgsConstructor
public class OrganizationAttendanceAdapter implements OrganizationAttendancePort {
    private final JdbcClient db;
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private List<Sheet> sheets(long companyId, Long employeeId, LocalDate from, LocalDate to, int page, int size) {
        if (employeeId != null) {
            return db.sql("""
                    select s.employee_id,e.full_name,s.work_date,s.check_in_at,s.check_out_at,s.mark,s.work_units,s.source
                    from org_timesheet s join org_employee e on e.id=s.employee_id
                    where s.company_id=? and s.employee_id=? and s.work_date>=? and s.work_date<?
                    order by s.work_date limit ? offset ?
                    """).params(companyId, employeeId, from, to, size, page * size).query(Sheet.class).list();
        }
        if (page == 0 || to.equals(from.plusDays(1))) {
            return db.sql("""
                    select s.employee_id,e.full_name,s.work_date,s.check_in_at,s.check_out_at,s.mark,s.work_units,s.source
                    from (
                        select employee_id,work_date,check_in_at,check_out_at,mark,work_units,source
                        from org_timesheet where company_id=? and work_date>=? and work_date<?
                        order by work_date,employee_id limit ? offset ?
                    ) s join org_employee e on e.id=s.employee_id
                    order by s.work_date,s.employee_id
                    """).params(companyId, from, to, size, page * size).query(Sheet.class).list();
        }
        return monthlyPage(companyId, from, to, (long) page * size, size);
    }

    private List<Sheet> monthlyPage(long companyId, LocalDate from, LocalDate to, long skip, int size) {
        return db.sql("""
                with days as (
                    select work_date,count(*) n from org_timesheet
                    where company_id=:cid and work_date>=:from and work_date<:to
                    group by work_date
                ), spans as (
                    select work_date,n,cast(sum(n) over (order by work_date) as bigint) as last_row from days
                ), bounds as (
                    select min(work_date) first_day,max(work_date) last_day,min(last_row-n) preceding_rows
                    from spans where last_row>:skip and last_row-n<:endRow
                )
                select s.employee_id,e.full_name,s.work_date,s.check_in_at,s.check_out_at,s.mark,s.work_units,s.source
                from (
                    select employee_id,work_date,check_in_at,check_out_at,mark,work_units,source
                    from org_timesheet where company_id=:cid
                      and work_date between (select first_day from bounds) and (select last_day from bounds)
                    order by work_date,employee_id limit :size offset (:skip-(select preceding_rows from bounds))
                ) s join org_employee e on e.id=s.employee_id
                order by s.work_date,s.employee_id
                """).param("cid", companyId).param("from", from).param("to", to)
                .param("skip", skip).param("endRow", skip + size).param("size", size)
                .query(Sheet.class).list();
    }

    @Override
    public Policy policy(long companyId) {
        return db.sql("""
                select coalesce(p.work_start,time '08:00') work_start,coalesce(p.work_end,time '17:30') work_end,
                coalesce(p.break_minutes,90) break_minutes,coalesce(p.late_grace_minutes,10) late_grace_minutes,
                coalesce(p.workdays,'1,2,3,4,5,6') workdays,coalesce(p.tour_day_units,1) tour_day_units
                from org_company c left join org_attendance_policy p on p.company_id=c.id where c.id=?
                """).param(companyId).query(Policy.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    public Id changePolicy(long companyId, PolicyForm form) {
        return db.sql("""
                insert into org_attendance_policy(company_id,work_start,work_end,break_minutes,late_grace_minutes,
                                                  workdays,tour_day_units,checkin_method)
                values (:cid,:workStart,:workEnd,:breakMinutes,:lateGraceMinutes,:workdays,:tourDayUnits,'MANUAL')
                on conflict(company_id) do update set work_start=excluded.work_start,work_end=excluded.work_end,
                break_minutes=excluded.break_minutes,late_grace_minutes=excluded.late_grace_minutes,
                workdays=excluded.workdays,tour_day_units=excluded.tour_day_units,updated_at=now()
                returning id
                """)
                .param("workStart", form.workStart())
                .param("workEnd", form.workEnd())
                .param("breakMinutes", form.breakMinutes())
                .param("lateGraceMinutes", form.lateGraceMinutes())
                .param("workdays", form.workdays())
                .param("tourDayUnits", form.tourDayUnits()).param("cid", companyId).query(Id.class).single();
    }

    @Override
    public Id clock(long companyId, long employeeId, Punch form) {
        lockEmployee(db, companyId, employeeId);
        var now = OffsetDateTime.now(ZONE);
        var date = now.toLocalDate();
        var policy = policy(companyId);
        if ("IN".equals(form.action())) {
            if (!Arrays.asList(policy.workdays().split(",")).contains(String.valueOf(date.getDayOfWeek().getValue())))
                throw new ApplicationException("Ngoài ngày làm việc");
            return db.sql("""
                    insert into org_timesheet(company_id,employee_id,work_date,check_in_at,mark)
                    values (?,?,?,?,'V') on conflict do nothing returning id
                    """).params(companyId, employeeId, date, now).query(Id.class).optional()
                    .orElseThrow(() -> new ApplicationException("Đã có công trong ngày"));
        }
        var in = db.sql("""
                select check_in_at from org_timesheet where employee_id=? and work_date=? and not locked
                and source='APP' and check_in_at is not null and check_out_at is null for update
                """).params(employeeId, date).query(OffsetDateTime.class).optional()
                .orElseThrow(() -> new ApplicationException("Chưa vào ca hoặc đã kết ca"));
        var credit = Workday.calculate(policy.workStart(), policy.workEnd(), policy.breakMinutes(),
                policy.lateGraceMinutes(), in.atZoneSameInstant(ZONE).toLocalTime(), now.toLocalTime());
        return db.sql("""
                update org_timesheet set check_out_at=?,mark=?,work_units=?,updated_at=now()
                where employee_id=? and work_date=? returning id
                """).params(now, credit.mark(), credit.units(), employeeId, date).query(Id.class).single();
    }

    @Override
    public List<Sheet> today(long companyId, Long employeeId, int page, int size) {
        LocalDate date = LocalDate.now(ZONE);
        return sheets(companyId, employeeId, date, date.plusDays(1), page, size);
    }

    @Override
    public List<Sheet> monthly(long companyId, Long employeeId, YearMonth month, int page, int size) {
        return sheets(companyId, employeeId, month.atDay(1), month.plusMonths(1).atDay(1), page, size);
    }

    @Override
    public Id correct(long companyId, long employeeId, Correction form) {
        lockEmployee(db, companyId, employeeId);
        return db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,mark,work_units,source,description)
                values (:cid,:eid,:workDate,:mark,case :mark when 'H' then 0.5 when 'V' then 0 when 'P' then 0
                  when 'T' then coalesce((select tour_day_units from org_attendance_policy where company_id=:cid),1)
                  else 1 end,'MANUAL',:reason)
                on conflict(employee_id,work_date) do update set mark=excluded.mark,work_units=excluded.work_units,
                  description=excluded.description,source='MANUAL',updated_at=now()
                where not org_timesheet.locked returning id
                """)
                .param("workDate", form.workDate())
                .param("mark", form.mark())
                .param("reason", form.reason()).param("cid", companyId).param("eid", employeeId).query(Id.class).optional()
                .orElseThrow(() -> new ApplicationException("Bảng công đã khóa"));
    }

    @Override
    public Id request(long companyId, long employeeId, LeaveForm form) {
        lockEmployee(db, companyId, employeeId);
        return db.sql("""
                insert into org_leave_request(company_id,employee_id,kind,from_at,to_at,reason)
                values (:cid,:eid,:kind,:fromAt,:toAt,:reason) returning id
                """)
                .param("kind", form.kind())
                .param("fromAt", form.fromAt())
                .param("toAt", form.toAt())
                .param("reason", form.reason()).param("cid", companyId).param("eid", employeeId).query(Id.class).single();
    }

    @Override
    public List<Leave> requests(long companyId, int page, int size) {
        return db.sql("""
                select r.id,r.employee_id,r.kind,r.from_at,r.to_at,r.reason,r.status,r.approve_note
                from (select id from org_leave_request where company_id=? order by id desc limit ? offset ?) page
                join org_leave_request r on r.id=page.id order by page.id desc
                """).params(companyId, size, page * size).query(Leave.class).list();
    }

    @Override
    public Id review(long companyId, long id, Review form) {
        var leave = db.sql("""
                update org_leave_request set status=?,approved_by=?,approved_at=now(),approve_note=?,updated_at=now()
                where company_id=? and id=? and status='PENDING'
                  and exists(select 1 from org_employee where id=? and company_id=? and status='ACTIVE')
                returning id,employee_id,kind,from_at,to_at,reason,status,approve_note
                """).params(form.approved() ? "APPROVED" : "REJECTED", form.approverId(), form.note(),
                        companyId, id, form.approverId(), companyId).query(Leave.class).optional()
                .orElseThrow(() -> new ApplicationException("Đơn hoặc người duyệt không hợp lệ"));
        if (form.approved() && "LEAVE".equals(leave.kind())) {
            lockEmployee(db, companyId, leave.employeeId());
            checkOverlap(db, leave.employeeId(), leave.fromAt(), leave.toAt(), null);
            db.sql("""
                    insert into org_work_schedule(company_id,employee_id,kind,title,start_at,end_at,leave_request_id)
                    values (?,?,'LEAVE','Nghỉ phép',?,?,?)
                    """).params(companyId, leave.employeeId(), leave.fromAt(), leave.toAt(), id).update();
            var policy = policy(companyId);
            var from = leave.fromAt().atZoneSameInstant(ZONE);
            var to = leave.toAt().atZoneSameInstant(ZONE);
            var first = from.toLocalTime().isAfter(policy.workStart()) ? from.toLocalDate().plusDays(1) : from.toLocalDate();
            var last = to.toLocalTime().isBefore(policy.workEnd()) ? to.toLocalDate().minusDays(1) : to.toLocalDate();
            if (!first.isAfter(last)) {
                db.sql("""
                        insert into org_timesheet(company_id,employee_id,work_date,mark,source,leave_request_id)
                        select ?,?,d::date,'P','LEAVE_REQUEST',? from generate_series(?::date,?::date,interval '1 day') d
                        where extract(isodow from d)::int::text=any(string_to_array(?,','))
                        """).params(companyId, leave.employeeId(), id, first, last, policy.workdays()).update();
            }
        }
        return new Id(id);
    }
}
