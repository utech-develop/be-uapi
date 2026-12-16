package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.dto.command.OrganizationCommands.Correction;
import com.unou.application.dto.command.OrganizationCommands.LeaveForm;
import com.unou.application.dto.command.OrganizationCommands.PolicyForm;
import com.unou.application.dto.command.OrganizationCommands.Review;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Leave;
import com.unou.application.dto.result.OrganizationResults.Policy;
import com.unou.application.dto.result.OrganizationResults.Sheet;
import com.unou.application.port.out.OrganizationAttendancePort;
import com.unou.domain.service.Workday;
import com.unou.infrastructure.persistence.repository.organization.AttendancePolicyRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeRepository;
import com.unou.infrastructure.persistence.repository.organization.LeaveRequestRepository;
import com.unou.infrastructure.persistence.repository.organization.TimesheetRepository;
import com.unou.infrastructure.persistence.repository.organization.WorkScheduleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationAttendancePersistenceAdapter implements OrganizationAttendancePort {
    private final EmployeeRepository employeeRepo;
    private final WorkScheduleRepository workScheduleRepo;
    private final TimesheetRepository timesheetRepo;
    private final AttendancePolicyRepository attendancePolicyRepo;
    private final LeaveRequestRepository leaveRequestRepo;

    @Override
    public Optional<Long> lockActiveEmployee(long companyId, long employeeId) {
        return employeeRepo.lockActiveEmployee(companyId, employeeId);
    }

    @Override
    public boolean overlaps(long employeeId, OffsetDateTime start, OffsetDateTime end, Long sameEvent) {
        return workScheduleRepo.overlaps(employeeId, start, end, sameEvent);
    }

    @Override
    public List<Sheet> sheets(long companyId, Long employeeId, LocalDate from, LocalDate to, int page, int size) {
        return timesheetRepo.sheets(companyId, employeeId, from, to, page, size);
    }

    @Override
    public Optional<Policy> policy(long companyId) {
        return attendancePolicyRepo.policy(companyId);
    }

    @Override
    public Id changePolicy(long companyId, PolicyForm form) {
        return attendancePolicyRepo.changePolicy(companyId, form);
    }

    @Override
    public Optional<Id> clockIn(long companyId, long employeeId, LocalDate date, OffsetDateTime now) {
        return timesheetRepo.clockIn(companyId, employeeId, date, now);
    }

    @Override
    public Optional<OffsetDateTime> lockOpenPunch(long employeeId, LocalDate date) {
        return timesheetRepo.lockOpenPunch(employeeId, date);
    }

    @Override
    public Id clockOut(long employeeId, LocalDate date, OffsetDateTime now, Workday.Credit credit) {
        return timesheetRepo.clockOut(employeeId, date, now, credit);
    }

    @Override
    public Optional<Id> correct(long companyId, long employeeId, Correction form, BigDecimal units) {
        return timesheetRepo.correct(companyId, employeeId, form, units);
    }

    @Override
    public Id request(long companyId, long employeeId, LeaveForm form) {
        return leaveRequestRepo.request(companyId, employeeId, form);
    }

    @Override
    public List<Leave> requests(long companyId, int page, int size) {
        return leaveRequestRepo.requests(companyId, page, size);
    }

    @Override
    public Optional<Leave> review(long companyId, long id, Review form, String status) {
        return leaveRequestRepo.review(companyId, id, form, status);
    }

    @Override
    public void insertLeave(long companyId, Leave leave, long id) {
        workScheduleRepo.insertLeave(companyId, leave, id);
    }

    @Override
    public void recordLeave(long companyId, long employeeId, long id, LocalDate first, LocalDate last, String workdays) {
        timesheetRepo.recordLeave(companyId, employeeId, id, first, last, workdays);
    }
}
