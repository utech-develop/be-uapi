package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.Correction;
import com.unou.application.dto.command.OrganizationCommands.LeaveForm;
import com.unou.application.dto.command.OrganizationCommands.PolicyForm;
import com.unou.application.dto.command.OrganizationCommands.Punch;
import com.unou.application.dto.command.OrganizationCommands.Review;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Leave;
import com.unou.application.dto.result.OrganizationResults.Policy;
import com.unou.application.dto.result.OrganizationResults.Sheet;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.OrganizationAttendanceUseCase;
import com.unou.application.port.out.OrganizationAttendancePort;
import com.unou.domain.service.Workday;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationAttendanceService implements OrganizationAttendanceUseCase {
    private final OrganizationAttendancePort port;
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Override
    @Transactional(readOnly = true)
    public Policy policy(long companyId) {
        return port.policy(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    @Transactional
    public Id changePolicy(long companyId, PolicyForm form) {
        if (Duration.between(form.workStart(), form.workEnd()).toMinutes()
                <= form.breakMinutes() + form.lateGraceMinutes()
                || form.workdays().split(",").length != Arrays.stream(form.workdays().split(",")).distinct().count()) {
            throw new ApplicationException("Ca làm hoặc ngày làm không hợp lệ");
        }
        return port.changePolicy(companyId, form);
    }

    @Override
    @Transactional
    public Id clock(long companyId, long employeeId, Punch form) {
        ScheduleGuard.lockEmployee(port, companyId, employeeId);
        var now = OffsetDateTime.now(ZONE);
        var date = now.toLocalDate();
        var policy = policy(companyId);
        if ("IN".equals(form.action())) {
            if (!Arrays.asList(policy.workdays().split(",")).contains(String.valueOf(date.getDayOfWeek().getValue())))
                throw new ApplicationException("Ngoài ngày làm việc");
            return port.clockIn(companyId, employeeId, date, now)
                    .orElseThrow(() -> new ApplicationException("Đã có công trong ngày"));
        }
        var in = port.lockOpenPunch(employeeId, date)
                .orElseThrow(() -> new ApplicationException("Chưa vào ca hoặc đã kết ca"));
        var credit = Workday.calculate(policy.workStart(), policy.workEnd(), policy.breakMinutes(),
                policy.lateGraceMinutes(), in.atZoneSameInstant(ZONE).toLocalTime(), now.toLocalTime());
        return port.clockOut(employeeId, date, now, credit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sheet> today(long companyId, Long employeeId, int page, int size) {
        LocalDate date = LocalDate.now(ZONE);
        return port.sheets(companyId, employeeId, date, date.plusDays(1), page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sheet> monthly(long companyId, Long employeeId, YearMonth month, int page, int size) {
        return port.sheets(companyId, employeeId, month.atDay(1), month.plusMonths(1).atDay(1), page, size);
    }

    @Override
    @Transactional
    public Id correct(long companyId, long employeeId, Correction form) {
        ScheduleGuard.lockEmployee(port, companyId, employeeId);
        var units = switch (form.mark()) {
            case "V", "P" -> BigDecimal.ZERO;
            case "H" -> BigDecimal.valueOf(0.5);
            case "T" -> policy(companyId).tourDayUnits();
            case "X", "M" -> BigDecimal.ONE;
            default -> throw new ApplicationException("Ký hiệu công không hợp lệ");
        };
        return port.correct(companyId, employeeId, form, units)
                .orElseThrow(() -> new ApplicationException("Bảng công đã khóa"));
    }

    @Override
    @Transactional
    public Id request(long companyId, long employeeId, LeaveForm form) {
        if (!form.toAt().isAfter(form.fromAt()) || form.toAt().isAfter(form.fromAt().plusDays(366))) {
            throw new ApplicationException("Khoảng thời gian không hợp lệ");
        }
        ScheduleGuard.lockEmployee(port, companyId, employeeId);
        return port.request(companyId, employeeId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Leave> requests(long companyId, int page, int size) {
        return port.requests(companyId, page, size);
    }

    @Override
    @Transactional
    public Id review(long companyId, long id, Review form) {
        var leave = port.review(companyId, id, form, form.approved() ? "APPROVED" : "REJECTED")
                .orElseThrow(() -> new ApplicationException("Đơn hoặc người duyệt không hợp lệ"));
        if (form.approved() && "LEAVE".equals(leave.kind())) {
            ScheduleGuard.lockEmployee(port, companyId, leave.employeeId());
            ScheduleGuard.checkOverlap(port, leave.employeeId(), leave.fromAt(), leave.toAt(), null);
            port.insertLeave(companyId, leave, id);
            var policy = policy(companyId);
            var from = leave.fromAt().atZoneSameInstant(ZONE);
            var to = leave.toAt().atZoneSameInstant(ZONE);
            var first = from.toLocalTime().isAfter(policy.workStart()) ? from.toLocalDate().plusDays(1) : from.toLocalDate();
            var last = to.toLocalTime().isBefore(policy.workEnd()) ? to.toLocalDate().minusDays(1) : to.toLocalDate();
            if (!first.isAfter(last)) {
                port.recordLeave(companyId, leave.employeeId(), id, first, last, policy.workdays());
            }
        }
        return new Id(id);
    }
}
