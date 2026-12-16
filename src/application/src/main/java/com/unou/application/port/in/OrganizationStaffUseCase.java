package com.unou.application.port.in;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;

public interface OrganizationStaffUseCase {
    Invitation invite(long companyId, Invite form);

    List<Invitation> importEmployees(long companyId, List<Invite> rows);

    Id accept(long companyId, Acceptance form);

    List<Employee> employees(long companyId, int page, int size);

    Employee employee(long companyId, long employeeId);

    Id changeEmployee(long companyId, long employeeId, ChangeEmployee form);

    List<Task> tasks(long companyId, long employeeId, int page, int size);

    Id assign(long companyId, Assignment form);

    List<Schedule> calendar(long companyId, Long employeeId, YearMonth month, int page, int size);

    Id cancelSchedule(long companyId, long id);
}
