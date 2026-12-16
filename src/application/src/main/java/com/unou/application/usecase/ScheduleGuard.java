package com.unou.application.usecase;

import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ScheduleConflictException;
import com.unou.application.port.out.OrganizationSchedulePort;
import java.time.OffsetDateTime;

final class ScheduleGuard {
    private ScheduleGuard() {}

    static void lockEmployee(OrganizationSchedulePort port, long companyId, long employeeId) {
        port.lockActiveEmployee(companyId, employeeId)
                .orElseThrow(() -> new ApplicationException("Nhân viên không thuộc doanh nghiệp hoặc chưa hoạt động"));
    }

    static void checkOverlap(OrganizationSchedulePort port, long employeeId, OffsetDateTime start,
                             OffsetDateTime end, Long sameEvent) {
        if (port.overlaps(employeeId, start, end, sameEvent))
            throw new ScheduleConflictException();
    }
}
