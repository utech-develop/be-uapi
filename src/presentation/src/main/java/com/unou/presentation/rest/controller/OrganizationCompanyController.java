package com.unou.presentation.rest.controller;

import com.unou.presentation.rest.request.OrganizationRequests.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationCompanyController {
    private final OrganizationCompanyUseCase service;

    @PostMapping
    public Id createCompany(
            @Valid @RequestBody ProfileRequest form) {
        return service.createCompany(form.command());
    }

    @GetMapping("/{companyId}")
    public Company profile(
            @PathVariable @Positive long companyId) {
        return service.profile(companyId);
    }

    @PutMapping("/{companyId}")
    public Id updateProfile(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody ProfileRequest form) {
        return service.updateProfile(companyId, form.command());
    }

    @PostMapping("/{companyId}/documents")
    public Id submitDocument(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody DocumentFormRequest form) {
        return service.submitDocument(companyId, form.command());
    }

    @GetMapping("/{companyId}/documents")
    public List<Document> documents(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.documents(companyId, page, size);
    }

    @GetMapping("/pending")
    public List<Company> pending(
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.pending(page, size);
    }

    @PatchMapping("/{companyId}/verification")
    public Id verify(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody DecisionRequest form) {
        return service.verify(companyId, form.command());
    }

    @PutMapping("/{companyId}/settings")
    public Id configure(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody SettingFormRequest form) {
        return service.configure(companyId, form.command());
    }

    @GetMapping("/{companyId}/settings")
    public List<Setting> settings(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.settings(companyId, page, size);
    }
}
