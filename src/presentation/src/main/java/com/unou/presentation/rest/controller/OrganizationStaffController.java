package com.unou.presentation.rest.controller;

import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.port.in.OrganizationStaffUseCase;
import com.unou.presentation.rest.request.OrganizationRequests.*;
import com.unou.presentation.validation.EmployeeSheet;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationStaffController {
    private final OrganizationStaffUseCase service;
    private final EmployeeSheet sheet;

    @PostMapping("/{companyId}/employees")
    public Invitation invite(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody InviteRequest form) {
        return service.invite(companyId, form.command());
    }

    @PostMapping("/{companyId}/employees/import")
    public List<Invitation> importEmployees(
            @PathVariable @Positive long companyId,
            @RequestParam("file") MultipartFile rows) {
        return service.importEmployees(companyId, sheet.read(rows));
    }

    @PostMapping("/{companyId}/invitations/accept")
    public Id accept(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody AcceptanceRequest form) {
        return service.accept(companyId, form.command());
    }

    @GetMapping("/{companyId}/employees")
    public List<Employee> employees(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.employees(companyId, page, size);
    }

    @GetMapping("/{companyId}/employees/{employeeId}")
    public Employee employee(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId) {
        return service.employee(companyId, employeeId);
    }

    @PatchMapping("/{companyId}/employees/{employeeId}")
    public Id changeEmployee(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @Valid @RequestBody ChangeEmployeeRequest form) {
        return service.changeEmployee(companyId, employeeId, form.command());
    }

    @GetMapping("/{companyId}/employees/{employeeId}/tasks")
    public List<Task> tasks(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long employeeId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.tasks(companyId, employeeId, page, size);
    }

    @PostMapping("/{companyId}/schedules")
    public Id assign(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody AssignmentRequest form) {
        return service.assign(companyId, form.command());
    }

    @GetMapping("/{companyId}/schedules")
    public List<Schedule> calendar(
            @PathVariable @Positive long companyId,
            @RequestParam(required = false) @Positive Long employeeId,
            @RequestParam @DateTimeFormat(pattern = "uuuu-MM") YearMonth month,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.calendar(companyId, employeeId, month, page, size);
    }

    @DeleteMapping("/{companyId}/schedules/{id}")
    public Id cancelSchedule(
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long id) {
        return service.cancelSchedule(companyId, id);
    }
}
