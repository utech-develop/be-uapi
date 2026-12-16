package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.OrganizationAttendanceUseCase;
import com.unou.application.port.out.OrganizationAttendancePort;
import java.time.Duration;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationAttendanceService implements OrganizationAttendanceUseCase {
    private final OrganizationAttendancePort port;

    @Override
    @Transactional(readOnly = true)
    public Policy policy(long companyId) {
        return port.policy(companyId);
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
        return port.clock(companyId, employeeId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sheet> today(long companyId, Long employeeId, int page, int size) {
        return port.today(companyId, employeeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sheet> monthly(long companyId, Long employeeId, YearMonth month, int page, int size) {
        return port.monthly(companyId, employeeId, month, page, size);
    }

    @Override
    @Transactional
    public Id correct(long companyId, long employeeId, Correction form) {
        return port.correct(companyId, employeeId, form);
    }

    @Override
    @Transactional
    public Id request(long companyId, long employeeId, LeaveForm form) {
        if (!form.toAt().isAfter(form.fromAt()) || form.toAt().isAfter(form.fromAt().plusDays(366))) {
            throw new ApplicationException("Khoảng thời gian không hợp lệ");
        }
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
        return port.review(companyId, id, form);
    }
}
