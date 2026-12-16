package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.port.out.OrganizationEventPort;
import com.unou.infrastructure.persistence.repository.organization.CompanyProfileRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeRepository;
import com.unou.infrastructure.persistence.repository.organization.EventAssignmentRepository;
import com.unou.infrastructure.persistence.repository.organization.SubscriptionRepository;
import com.unou.infrastructure.persistence.repository.organization.TourAttendanceRepository;
import com.unou.infrastructure.persistence.repository.organization.WorkScheduleRepository;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationEventPersistenceAdapter implements OrganizationEventPort {
    private final CompanyProfileRepository companyProfileRepo;
    private final EmployeeRepository employeeRepo;
    private final WorkScheduleRepository workScheduleRepo;
    private final SubscriptionRepository subscriptionRepo;
    private final EventAssignmentRepository eventAssignmentRepo;
    private final TourAttendanceRepository tourAttendanceRepo;

    @Override
    public Optional<Long> lockActiveCompany(long companyId) {
        return companyProfileRepo.lockActiveCompany(companyId);
    }

    @Override
    public Optional<Long> lockActiveEmployee(long companyId, long employeeId) {
        return employeeRepo.lockActiveEmployee(companyId, employeeId);
    }

    @Override
    public boolean overlaps(long employeeId, OffsetDateTime start, OffsetDateTime end, Long sameEvent) {
        return workScheduleRepo.overlaps(employeeId, start, end, sameEvent);
    }

    @Override
    public boolean quotaReached(long companyId, Long eventId) {
        return subscriptionRepo.quotaReached(companyId, eventId);
    }

    @Override
    public boolean validMember(long companyId, Long userId, Long employeeId, Long roleId) {
        return eventAssignmentRepo.validMember(companyId, userId, employeeId, roleId);
    }

    @Override
    public void reserveEvent(long companyId, long employeeId, long eventId, String title, OffsetDateTime start, OffsetDateTime end) {
        workScheduleRepo.reserveEvent(companyId, employeeId, eventId, title, start, end);
    }

    @Override
    public Optional<Long> lockTourEmployee(long eventId, long userId) {
        return employeeRepo.lockTourEmployee(eventId, userId);
    }

    @Override
    public void recalculateTour(long employeeId, long userId, ZonedDateTime start) {
        tourAttendanceRepo.recalculateTour(employeeId, userId, start);
    }

    @Override
    public void creditTour(long attendanceId) {
        tourAttendanceRepo.creditTour(attendanceId);
    }
}
