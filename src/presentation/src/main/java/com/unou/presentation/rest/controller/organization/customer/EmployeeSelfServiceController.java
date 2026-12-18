package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.port.in.OrganizationStaffUseCase;
import com.unou.application.port.in.OrganizationAttendanceUseCase;
import com.unou.presentation.rest.request.OrganizationRequests.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class EmployeeSelfServiceController {
    private final OrganizationStaffUseCase staff;
    private final OrganizationAttendanceUseCase attendance;

    @Operation(summary = "Chấp nhận lời mời tham gia doanh nghiệp")
    @PostMapping("/{companyId}/invitations/accept")
    public Id accept(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody AcceptanceRequest form) {
        return staff.accept(companyId, form.command());
    }

    @Operation(summary = "Ghi nhận giờ vào hoặc tan ca")
    @PostMapping("/{companyId}/employees/{employeeId}/clock")
    public Id clock(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody PunchRequest form) {
        return attendance.clock(companyId, employeeId, form.command());
    }

    @Operation(summary = "Gửi đơn xin nghỉ phép")
    @PostMapping("/{companyId}/employees/{employeeId}/requests")
    public Id request(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody LeaveFormRequest form) {
        return attendance.request(companyId, employeeId, form.command());
    }
}
