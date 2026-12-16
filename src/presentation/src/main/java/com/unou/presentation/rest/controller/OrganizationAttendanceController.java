package com.unou.presentation.rest.controller;

import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.port.in.OrganizationAttendanceUseCase;
import com.unou.presentation.rest.request.OrganizationRequests.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationAttendanceController {
    private final OrganizationAttendanceUseCase service;

    @GetMapping("/{companyId}/policy")
    public Policy policy(
            @PathVariable @Positive long companyId) {
        return service.policy(companyId);
    }

    @PutMapping("/{companyId}/policy")
    public Id changePolicy(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody PolicyFormRequest form) {
        return service.changePolicy(companyId, form.command());
    }

    @PostMapping("/{companyId}/employees/{employeeId}/clock")
    public Id clock(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody PunchRequest form) {
        return service.clock(companyId, employeeId, form.command());
    }

    @GetMapping("/{companyId}/attendance/today")
    public List<Sheet> today(
            @PathVariable @Positive long companyId,
            @RequestParam(required = false) @Positive Long employeeId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.today(companyId, employeeId, page, size);
    }

    @GetMapping("/{companyId}/attendance")
    public List<Sheet> monthly(
            @PathVariable @Positive long companyId,
            @RequestParam(required = false) @Positive Long employeeId,
            @RequestParam @DateTimeFormat(pattern = "uuuu-MM") YearMonth month,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.monthly(companyId, employeeId, month, page, size);
    }

    @PutMapping("/{companyId}/employees/{employeeId}/attendance")
    public Id correct(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody CorrectionRequest form) {
        return service.correct(companyId, employeeId, form.command());
    }

    @PostMapping("/{companyId}/employees/{employeeId}/requests")
    public Id request(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody LeaveFormRequest form) {
        return service.request(companyId, employeeId, form.command());
    }

    @GetMapping("/{companyId}/requests")
    public List<Leave> requests(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.requests(companyId, page, size);
    }

    @PatchMapping("/{companyId}/requests/{id}")
    public Id review(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long id,
            @Valid @RequestBody ReviewRequest form) {
        return service.review(companyId, id, form.command());
    }
}
