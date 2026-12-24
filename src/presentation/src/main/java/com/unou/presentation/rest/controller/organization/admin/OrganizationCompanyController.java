package com.unou.presentation.rest.controller.organization.admin;

import com.unou.presentation.rest.request.OrganizationRequests.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import com.unou.application.port.in.CompanyVerificationUseCase;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationCompanyController {
    private final OrganizationCompanyUseCase service;
    private final CompanyVerificationUseCase verifications;

    @Operation(summary = "Xem hồ sơ doanh nghiệp")
    @GetMapping("/{companyId}")
    public Company profile(
            @PathVariable @Positive long companyId) {
        return service.profile(companyId);
    }

    @Operation(summary = "Cập nhật hồ sơ doanh nghiệp")
    @PutMapping("/{companyId}")
    public Id updateProfile(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody ProfileRequest form) {
        return service.updateProfile(companyId, form.command());
    }

    @Operation(summary = "Gửi hồ sơ xác minh doanh nghiệp")
    @PostMapping("/{companyId}/documents")
    public Id submitDocument(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody DocumentFormRequest form) {
        return service.submitDocument(companyId, form.command());
    }

    @Operation(summary = "Xem danh sách hồ sơ doanh nghiệp")
    @GetMapping("/{companyId}/documents")
    public List<Document> documents(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.documents(companyId, page, size);
    }

    @Operation(summary = "Xem danh sách doanh nghiệp chờ xác minh")
    @GetMapping("/pending")
    public List<Company> pending(
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.pending(page, size);
    }

    @Operation(summary = "Duyệt hoặc từ chối xác minh doanh nghiệp")
    @PatchMapping("/{companyId}/verification")
    public Id verify(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody DecisionRequest form) {
        return service.verify(companyId, form.command());
    }

    @Operation(summary = "Duyệt hoặc từ chối lần xác minh doanh nghiệp")
    @PatchMapping("/{companyId}/verification/review")
    public com.unou.application.dto.result.CompanyVerificationResult reviewVerification(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody DecisionRequest form) {
        return verifications.review(companyId, form.approved(), form.note(), form.actorUserId());
    }

    @Operation(summary = "Cập nhật cài đặt doanh nghiệp")
    @PutMapping("/{companyId}/settings")
    public Id configure(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody SettingFormRequest form) {
        return service.configure(companyId, form.command());
    }

    @Operation(summary = "Xem danh sách cài đặt doanh nghiệp")
    @GetMapping("/{companyId}/settings")
    public List<Setting> settings(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.settings(companyId, page, size);
    }
}
