package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Correction;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Sheet;
import com.unou.domain.service.Workday;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TimesheetRepository {
    private final JdbcClient db;

    public List<Sheet> sheets(long companyId, Long employeeId, LocalDate from, LocalDate to, int page, int size) {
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

    public Optional<Id> clockIn(long companyId, long employeeId, LocalDate date, OffsetDateTime now) {
        return db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,check_in_at,mark)
                values (?,?,?,?,'V') on conflict do nothing returning id
                """).params(companyId, employeeId, date, now).query(Id.class).optional();
    }

    public Optional<OffsetDateTime> lockOpenPunch(long employeeId, LocalDate date) {
        return db.sql("""
                select check_in_at from org_timesheet where employee_id=? and work_date=? and not locked
                and source='APP' and check_in_at is not null and check_out_at is null for update
                """).params(employeeId, date).query(OffsetDateTime.class).optional();
    }

    public Id clockOut(long employeeId, LocalDate date, OffsetDateTime now, Workday.Credit credit) {
        return db.sql("""
                update org_timesheet set check_out_at=?,mark=?,work_units=?,updated_at=now()
                where employee_id=? and work_date=? returning id
                """).params(now, credit.mark(), credit.units(), employeeId, date).query(Id.class).single();
    }

    public Optional<Id> correct(long companyId, long employeeId, Correction form, BigDecimal units) {
        return db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,mark,work_units,source,description)
                values (:cid,:eid,:workDate,:mark,:units,'MANUAL',:reason)
                on conflict(employee_id,work_date) do update set mark=excluded.mark,work_units=excluded.work_units,
                  description=excluded.description,source='MANUAL',updated_at=now()
                where not org_timesheet.locked returning id
                """)
                .param("workDate", form.workDate())
                .param("units", units)
                .param("mark", form.mark())
                .param("reason", form.reason()).param("cid", companyId).param("eid", employeeId).query(Id.class).optional();
    }

    public void recordLeave(long companyId, long employeeId, long id, LocalDate first, LocalDate last, String workdays) {
        db.sql("""
                insert into org_timesheet(company_id,employee_id,work_date,mark,source,leave_request_id)
                select ?,?,d::date,'P','LEAVE_REQUEST',? from generate_series(?::date,?::date,interval '1 day') d
                where extract(isodow from d)::int::text=any(string_to_array(?,','))
                """).params(companyId, employeeId, id, first, last, workdays).update();
    }
}
