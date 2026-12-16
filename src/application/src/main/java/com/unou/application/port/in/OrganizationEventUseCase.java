package com.unou.application.port.in;

import java.time.Instant;

public interface OrganizationEventUseCase {
    void checkQuota(Long companyId, Long eventId);

    void validateMember(Long companyId, Long userId, Long employeeId, Long roleId);

    void schedule(Long companyId, Long employeeId, long eventId, String title, Instant startAt, Instant endAt);

    void recalculateTour(Long eventId, Long userId, Instant checkedAt);

    void creditTour(long attendanceId);
}
