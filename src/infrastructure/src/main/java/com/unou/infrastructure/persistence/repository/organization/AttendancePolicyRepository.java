package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.PolicyForm;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Policy;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AttendancePolicyRepository {
    private final JdbcClient db;

    public Optional<Policy> policy(long companyId) {
        return db.sql("""
                select coalesce(p.work_start,time '08:00') work_start,coalesce(p.work_end,time '17:30') work_end,
                coalesce(p.break_minutes,90) break_minutes,coalesce(p.late_grace_minutes,10) late_grace_minutes,
                coalesce(p.workdays,'1,2,3,4,5,6') workdays,coalesce(p.tour_day_units,1) tour_day_units
                from org_company c left join org_attendance_policy p on p.company_id=c.id where c.id=?
                """).param(companyId).query(Policy.class).optional();
    }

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
}
