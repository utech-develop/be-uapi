package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import com.unou.application.port.in.OrganizationBillingUseCase;
import com.unou.presentation.rest.request.OrganizationRequests.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationRegistrationController {
    private final OrganizationCompanyUseCase company;
    private final OrganizationBillingUseCase billing;

    @Operation(summary = "Đăng ký doanh nghiệp")
    @PostMapping
    public Id createCompany(
            @Valid @RequestBody ProfileRequest form) {
        return company.createCompany(form.command());
    }

    @Operation(summary = "Xem danh sách gói dịch vụ")
    @GetMapping("/plans")
    public List<Plan> plans(
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return billing.plans(page, size);
    }
}
