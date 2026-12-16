package com.unou.application.port.out;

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
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface OrganizationStaffPort extends OrganizationSchedulePort {
    Optional<Long> lockActiveCompany(long companyId);

    boolean exceedsStaffLimit(long companyId);

    List<Invitation> importEmployees(long companyId, List<Invite> rows);

    Optional<Id> accept(long companyId, Acceptance form);

    Optional<Employee> employee(long companyId, long employeeId);

    List<Employee> employees(long companyId, int page, int size);

    Optional<Id> changeEmployee(long companyId, long employeeId, ChangeEmployee form);

    List<Task> tasks(long companyId, long employeeId, int page, int size);

    int upsertMember(long companyId, Assignment form);

    Id insertSchedule(long companyId, Assignment form);

    List<Schedule> calendar(long companyId, Long employeeId, OffsetDateTime from, OffsetDateTime to, int page, int size);

    Optional<AssignmentKey> lockSchedule(long companyId, long id);

    boolean hasOpenTasks(AssignmentKey assignment);

    void removeLastMembership(AssignmentKey assignment, long id);

    void deleteSchedule(long companyId, long id);
}
