package com.unou.application.port.out;

import com.unou.application.dto.command.OrganizationCommands.Correction;
import com.unou.application.dto.command.OrganizationCommands.LeaveForm;
import com.unou.application.dto.command.OrganizationCommands.PolicyForm;
import com.unou.application.dto.command.OrganizationCommands.Review;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Leave;
import com.unou.application.dto.result.OrganizationResults.Policy;
import com.unou.application.dto.result.OrganizationResults.Sheet;
import com.unou.domain.service.Workday;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface OrganizationAttendancePort extends OrganizationSchedulePort {
    List<Sheet> sheets(long companyId, Long employeeId, LocalDate from, LocalDate to, int page, int size);

    Optional<Policy> policy(long companyId);

    Id changePolicy(long companyId, PolicyForm form);

    Optional<Id> clockIn(long companyId, long employeeId, LocalDate date, OffsetDateTime now);

    Optional<OffsetDateTime> lockOpenPunch(long employeeId, LocalDate date);

    Id clockOut(long employeeId, LocalDate date, OffsetDateTime now, Workday.Credit credit);

    Optional<Id> correct(long companyId, long employeeId, Correction form, BigDecimal units);

    Id request(long companyId, long employeeId, LeaveForm form);

    List<Leave> requests(long companyId, int page, int size);

    Optional<Leave> review(long companyId, long id, Review form, String status);

    void insertLeave(long companyId, Leave leave, long id);

    void recordLeave(long companyId, long employeeId, long id, LocalDate first, LocalDate last, String workdays);
}
