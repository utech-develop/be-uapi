package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.in.OrganizationStaffUseCase;
import com.unou.application.port.out.OrganizationStaffPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.ApplicationException;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationStaffService implements OrganizationStaffUseCase {
    private final OrganizationStaffPort port;

    @Override
    @Transactional
    public Invitation invite(long companyId, Invite form) {
        return port.invite(companyId, form);
    }

    @Override
    @Transactional
    public List<Invitation> importEmployees(long companyId, List<Invite> rows) {
        if (rows.isEmpty() || rows.size() > 500) {
            throw new ApplicationException("Cho phép từ 1 đến 500 dòng");
        }
        return port.importEmployees(companyId, rows);
    }

    @Override
    @Transactional
    public Id accept(long companyId, Acceptance form) {
        return port.accept(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> employees(long companyId, int page, int size) {
        return port.employees(companyId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Employee employee(long companyId, long employeeId) {
        return port.employee(companyId, employeeId);
    }

    @Override
    @Transactional
    public Id changeEmployee(long companyId, long employeeId, ChangeEmployee form) {
        return port.changeEmployee(companyId, employeeId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> tasks(long companyId, long employeeId, int page, int size) {
        return port.tasks(companyId, employeeId, page, size);
    }

    @Override
    @Transactional
    public Id assign(long companyId, Assignment form) {
        if (!form.endAt().isAfter(form.startAt()) || "EVENT".equals(form.kind()) != (form.eventId() != null)
                || (form.roleId() != null && form.eventId() == null)) {
            throw new ApplicationException("Lịch hoặc sự kiện không hợp lệ");
        }
        return port.assign(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Schedule> calendar(long companyId, Long employeeId, YearMonth month, int page, int size) {
        return port.calendar(companyId, employeeId, month, page, size);
    }

    @Override
    @Transactional
    public Id cancelSchedule(long companyId, long id) {
        return port.cancelSchedule(companyId, id);
    }
}
