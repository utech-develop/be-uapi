package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.Acceptance;
import com.unou.application.dto.command.OrganizationCommands.Assignment;
import com.unou.application.dto.command.OrganizationCommands.ChangeEmployee;
import com.unou.application.dto.command.OrganizationCommands.Invite;
import com.unou.application.dto.result.OrganizationResults.Employee;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invitation;
import com.unou.application.dto.result.OrganizationResults.Schedule;
import com.unou.application.dto.result.OrganizationResults.Task;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.exception.ScheduleConflictException;
import com.unou.application.port.in.OrganizationStaffUseCase;
import com.unou.application.port.out.OrganizationStaffPort;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationStaffService implements OrganizationStaffUseCase {
    private final OrganizationStaffPort port;

    private void lockCompany(long companyId) {
        port.lockActiveCompany(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp hoạt động"));
    }

    private void checkCapacity(long companyId) {
        if (port.exceedsStaffLimit(companyId))
            throw new ApplicationException("Vượt hạn mức nhân sự");
    }

    @Override
    @Transactional
    public Invitation invite(long companyId, Invite form) {
        return importEmployees(companyId, List.of(form)).getFirst();
    }

    @Override
    @Transactional
    public List<Invitation> importEmployees(long companyId, List<Invite> rows) {
        if (rows.isEmpty() || rows.size() > 500) {
            throw new ApplicationException("Cho phép từ 1 đến 500 dòng");
        }
        if (rows.stream().map(Invite::phone).distinct().count() != rows.size()
                || rows.stream().map(Invite::code).distinct().count() != rows.size())
            throw new ApplicationException("Trùng mã hoặc số điện thoại trong danh sách");
        lockCompany(companyId);
        var invites = port.importEmployees(companyId, rows);
        if (invites.size() != rows.size())
            throw new ApplicationException("Trùng số điện thoại hoặc phòng ban, chức danh không hợp lệ");
        checkCapacity(companyId);
        return invites;
    }

    @Override
    @Transactional
    public Id accept(long companyId, Acceptance form) {
        return port.accept(companyId, form).orElseThrow(() -> new ApplicationException("Lời mời không hợp lệ hoặc đã hết hạn"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> employees(long companyId, int page, int size) {
        return port.employees(companyId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Employee employee(long companyId, long employeeId) {
        return port.employee(companyId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên"));
    }

    @Override
    @Transactional
    public Id changeEmployee(long companyId, long employeeId, ChangeEmployee form) {
        return port.changeEmployee(companyId, employeeId, form)
                .orElseThrow(() -> new ApplicationException("Không thể cập nhật nhân viên hoặc đơn vị không hợp lệ"));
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
        ScheduleGuard.lockEmployee(port, companyId, form.employeeId());
        ScheduleGuard.checkOverlap(port, form.employeeId(), form.startAt(), form.endAt(), null);
        if (form.eventId() != null) {
            int count = port.upsertMember(companyId, form);
            if (count != 1) throw new ApplicationException("Sự kiện, thời gian hoặc vai trò không hợp lệ");
        }
        return port.insertSchedule(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Schedule> calendar(long companyId, Long employeeId, YearMonth month, int page, int size) {
        var start = month.atDay(1).atStartOfDay(ZoneId.of("Asia/Ho_Chi_Minh"));
        var from = start.toOffsetDateTime();
        var to = start.plusMonths(1).toOffsetDateTime();
        return port.calendar(companyId, employeeId, from, to, page, size);
    }

    @Override
    @Transactional
    public Id cancelSchedule(long companyId, long id) {
        var assignment = port.lockSchedule(companyId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lịch có thể hủy"));
        if (assignment.eventId() != null) {
            if (port.hasOpenTasks(assignment))
                throw new ScheduleConflictException("Không thể hủy lịch khi còn nhiệm vụ chưa hoàn thành");
            port.removeLastMembership(assignment, id);
        }
        port.deleteSchedule(companyId, id);
        return new Id(id);
    }
}
