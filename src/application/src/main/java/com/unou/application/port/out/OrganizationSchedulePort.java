package com.unou.application.port.out;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface OrganizationSchedulePort {
    Optional<Long> lockActiveEmployee(long companyId, long employeeId);

    boolean overlaps(long employeeId, OffsetDateTime start, OffsetDateTime end, Long sameEvent);
}
