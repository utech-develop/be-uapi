package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.dto.command.OrganizationCommands.Acceptance;
import com.unou.application.dto.command.OrganizationCommands.Assignment;
import com.unou.application.dto.command.OrganizationCommands.ChangeEmployee;
import com.unou.application.dto.command.OrganizationCommands.Invite;
import com.unou.application.dto.result.OrganizationResults.AssignmentKey;
import com.unou.application.dto.result.OrganizationResults.Employee;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invitation;
import com.unou.application.dto.result.OrganizationResults.Schedule;
import com.unou.application.dto.result.OrganizationResults.Task;
import com.unou.application.port.out.OrganizationStaffPort;
import com.unou.infrastructure.persistence.repository.organization.CompanyProfileRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeInviteRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeTaskRepository;
import com.unou.infrastructure.persistence.repository.organization.EventAssignmentRepository;
import com.unou.infrastructure.persistence.repository.organization.SubscriptionRepository;
import com.unou.infrastructure.persistence.repository.organization.WorkScheduleRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationStaffPersistenceAdapter implements OrganizationStaffPort {
    private final CompanyProfileRepository companyProfileRepo;
    private final EmployeeRepository employeeRepo;
    private final WorkScheduleRepository workScheduleRepo;
    private final SubscriptionRepository subscriptionRepo;
    private final EmployeeInviteRepository employeeInviteRepo;
    private final EmployeeJpaRepository employeeJpaRepo;
    private final EmployeeTaskRepository employeeTaskRepo;
    private final EventAssignmentRepository eventAssignmentRepo;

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
    public boolean exceedsStaffLimit(long companyId) {
        return subscriptionRepo.exceedsStaffLimit(companyId);
    }

    @Override
    public List<Invitation> importEmployees(long companyId, List<Invite> rows) {
        return employeeInviteRepo.importEmployees(companyId, rows);
    }

    @Override
    public Optional<Id> accept(long companyId, Acceptance form) {
        return employeeInviteRepo.accept(companyId, form);
    }

    @Override
    public Optional<Employee> employee(long companyId, long employeeId) {
        return employeeJpaRepo.findByCompany_IdAndId(companyId, employeeId)
                .map(e -> new Employee(e.getId(), e.getCode(), e.getFullName(), e.getPhone(), e.getEmail(),
                        e.getAccessRole().name(), e.getStatus().name(),
                        e.getDepartment() == null ? null : e.getDepartment().getId(),
                        e.getPosition() == null ? null : e.getPosition().getId()));
    }

    @Override
    public List<Employee> employees(long companyId, int page, int size) {
        return employeeRepo.employees(companyId, page, size);
    }

    @Override
    public Optional<Id> changeEmployee(long companyId, long employeeId, ChangeEmployee form) {
        return employeeRepo.changeEmployee(companyId, employeeId, form);
    }

    @Override
    public List<Task> tasks(long companyId, long employeeId, int page, int size) {
        return employeeTaskRepo.tasks(companyId, employeeId, page, size);
    }

    @Override
    public int upsertMember(long companyId, Assignment form) {
        return eventAssignmentRepo.upsertMember(companyId, form);
    }

    @Override
    public Id insertSchedule(long companyId, Assignment form) {
        return workScheduleRepo.insertSchedule(companyId, form);
    }

    @Override
    public List<Schedule> calendar(long companyId, Long employeeId, OffsetDateTime from, OffsetDateTime to, int page, int size) {
        return workScheduleRepo.calendar(companyId, employeeId, from, to, page, size);
    }

    @Override
    public Optional<AssignmentKey> lockSchedule(long companyId, long id) {
        return workScheduleRepo.lockSchedule(companyId, id);
    }

    @Override
    public boolean hasOpenTasks(AssignmentKey assignment) {
        return employeeTaskRepo.hasOpenTasks(assignment);
    }

    @Override
    public void removeLastMembership(AssignmentKey assignment, long id) {
        eventAssignmentRepo.removeLastMembership(assignment, id);
    }

    @Override
    public void deleteSchedule(long companyId, long id) {
        workScheduleRepo.deleteSchedule(companyId, id);
    }
}
