package com.unou.application.port.out;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;

public interface OrganizationEventPort extends OrganizationSchedulePort {
    Optional<Long> lockActiveCompany(long companyId);

    boolean quotaReached(long companyId, Long eventId);

    boolean validMember(long companyId, Long userId, Long employeeId, Long roleId);

    void reserveEvent(long companyId, long employeeId, long eventId, String title, OffsetDateTime start, OffsetDateTime end);

    Optional<Long> lockTourEmployee(long eventId, long userId);

    void recalculateTour(long employeeId, long userId, ZonedDateTime start);

    void creditTour(long attendanceId);
}
