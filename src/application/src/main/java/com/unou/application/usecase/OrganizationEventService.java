package com.unou.application.usecase;

import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.OrganizationEventUseCase;
import com.unou.application.port.out.OrganizationEventPort;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationEventService implements OrganizationEventUseCase {
    private final OrganizationEventPort port;

    @Override
    @Transactional
    public void checkQuota(Long companyId, Long eventId) {
        if (companyId == null) return;
        port.lockActiveCompany(companyId)
                .orElseThrow(() -> new ApplicationException("Doanh nghiệp không hoạt động"));
        if (port.quotaReached(companyId, eventId))
            throw new ApplicationException("Đã đạt hạn mức sự kiện hoặc người tham gia");
    }

    @Override
    @Transactional
    public void validateMember(Long companyId, Long userId, Long employeeId, Long roleId) {
        if (employeeId == null && roleId == null) return;
        if (companyId == null || !port.validMember(companyId, userId, employeeId, roleId))
            throw new ApplicationException("Nhân viên, tài khoản hoặc vai trò không thuộc doanh nghiệp của sự kiện");
    }

    @Override
    @Transactional
    public void schedule(Long companyId, Long employeeId, long eventId, String title, Instant startAt, Instant endAt) {
        if (employeeId == null) return;
        if (companyId == null) throw new ApplicationException("Sự kiện không thuộc doanh nghiệp");
        ScheduleGuard.lockEmployee(port, companyId, employeeId);
        var start = startAt.atOffset(ZoneOffset.UTC);
        var end = endAt.atOffset(ZoneOffset.UTC);
        if (!end.isAfter(start)) throw new ApplicationException("Khoảng thời gian sự kiện không hợp lệ");
        ScheduleGuard.checkOverlap(port, employeeId, start, end, eventId);
        port.reserveEvent(companyId, employeeId, eventId, title, start, end);
    }

    @Override
    @Transactional
    public void recalculateTour(Long eventId, Long userId, Instant checkedAt) {
        if (checkedAt == null || userId == null) return;
        var start = checkedAt.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDate()
                .atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"));
        var employee = port.lockTourEmployee(eventId, userId);
        if (employee.isEmpty()) return;
        port.recalculateTour(employee.get(), userId, start);
    }

    @Override
    @Transactional
    public void creditTour(long attendanceId) {
        port.creditTour(attendanceId);
    }
}
