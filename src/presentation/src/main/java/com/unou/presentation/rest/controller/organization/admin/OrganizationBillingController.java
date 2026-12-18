package com.unou.presentation.rest.controller.organization.admin;

import com.unou.application.dto.result.OrganizationResults.*;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.OrganizationBillingUseCase;
import com.unou.presentation.rest.request.OrganizationRequests.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies")
public class OrganizationBillingController {
    private final OrganizationBillingUseCase service;

    private final Environment env;

    private void verifyProvider(String key) {
        String expected = env.getProperty("org.settlement-key", "");
        if (expected.isBlank() || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                key.getBytes(StandardCharsets.UTF_8))) {
            throw new ApplicationException("Không xác thực được giao dịch");
        }
    }

    @Operation(summary = "Xem gói đăng ký và số dư doanh nghiệp")
    @GetMapping("/{companyId}/subscription")
    public Balance subscription(
            @PathVariable @Positive long companyId) {
        return service.subscription(companyId);
    }

    @Operation(summary = "Tạo đơn mua gói dịch vụ")
    @PostMapping("/{companyId}/orders")
    public Checkout order(
            @PathVariable @Positive long companyId,
            @Valid @RequestBody PurchaseRequest form) {
        return service.order(companyId, form.command());
    }

    @Operation(summary = "Xem lịch sử thanh toán")
    @GetMapping("/{companyId}/payments")
    public List<Payment> payments(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.payments(companyId, page, size);
    }

    @Operation(summary = "Xem danh sách hóa đơn")
    @GetMapping("/{companyId}/invoices")
    public List<Invoice> invoices(
            @PathVariable @Positive long companyId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return service.invoices(companyId, page, size);
    }

    @Operation(summary = "Xác nhận thanh toán đơn hàng")
    @PostMapping("/{companyId}/orders/{id}/settlement")
    public Id settle(
            @RequestHeader("X-Settlement-Key") String key,
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long id,
            @Valid @RequestBody SettlementRequest form) {
        verifyProvider(key);
        return service.settle(companyId, id, form.command());
    }

    @Operation(summary = "Phát hành hóa đơn")
    @PatchMapping("/{companyId}/invoices/{id}")
    public Id issue(
            @RequestHeader("X-Settlement-Key") String key,
            @PathVariable @Positive long companyId,
            @PathVariable @Positive long id,
            @Valid @RequestBody IssueRequest form) {
        verifyProvider(key);
        return service.issue(companyId, id, form.command());
    }
}
