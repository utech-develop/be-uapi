package com.unou.infrastructure.persistence.adapter;

import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ScheduleConflictException;
import org.springframework.jdbc.core.simple.JdbcClient;
import java.time.OffsetDateTime;

public final class ScheduleGuard {
    private ScheduleGuard() {}

    public static void lockEmployee(JdbcClient db, long companyId, long employeeId) {
        db.sql("select id from org_employee where company_id=? and id=? and status='ACTIVE' for update")
                .params(companyId, employeeId).query(Long.class).optional()
                .orElseThrow(() -> new ApplicationException("Nhân viên không thuộc doanh nghiệp hoặc chưa hoạt động"));
    }

    public static void checkOverlap(JdbcClient db, long employeeId, OffsetDateTime start,
                                    OffsetDateTime end, Long sameEvent) {
        if (db.sql("""
                select exists(select 1 from org_work_schedule where employee_id=?
                and period && tstzrange(?,?) and (?::bigint is null or event_id is distinct from ?))
                """).params(employeeId, start, end, sameEvent, sameEvent).query(Boolean.class).single())
            throw new ScheduleConflictException();
    }
}
