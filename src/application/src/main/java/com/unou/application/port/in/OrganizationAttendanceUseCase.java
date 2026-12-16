package com.unou.application.port.in;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;

public interface OrganizationAttendanceUseCase {
    Policy policy(long companyId);

    Id changePolicy(long companyId, PolicyForm form);

    Id clock(long companyId, long employeeId, Punch form);

    List<Sheet> today(long companyId, Long employeeId, int page, int size);

    List<Sheet> monthly(long companyId, Long employeeId, YearMonth month, int page, int size);

    Id correct(long companyId, long employeeId, Correction form);

    Id request(long companyId, long employeeId, LeaveForm form);

    List<Leave> requests(long companyId, int page, int size);

    Id review(long companyId, long id, Review form);
}
