package com.unou.application.dto.result;

import java.time.*;
import java.math.BigDecimal;

public final class OrganizationResults {
    private OrganizationResults() {}

    public record AssignmentKey(long employeeId, Long eventId) {}

    public record PaidOrder(long id, Long planId, String cycle, Integer smsQty) {}

    public record Id(long id) {}

    public record Company(long id,
            String slug,
            String name,
            String taxCode,
            String hotline,
            String email,
            String address,
            String logoUrl,
            String description,
            String verifyStatus,
            String verifyNote) {}

    public record Document(long id,
            String kind,
            String fileUrl,
            LocalDate expiryDate,
            String status,
            String reviewNote) {}

    public record Setting(long id,
            String kind,
            String code,
            String name) {}

    public record Invitation(long employeeId,
            String token) {}

    public record Employee(long id,
            String code,
            String fullName,
            String phone,
            String email,
            String accessRole,
            String status,
            Long departmentId,
            Long positionId) {}

    public record Task(long id,
            long eventId,
            String title,
            OffsetDateTime dueAt,
            String status) {}

    public record Schedule(long id,
            long employeeId,
            String fullName,
            String kind,
            String title,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            Long eventId,
            String eventName) {}

    public record Policy(LocalTime workStart,
            LocalTime workEnd,
            int breakMinutes,
            int lateGraceMinutes,
            String workdays,
            BigDecimal tourDayUnits) {}

    public record Sheet(long employeeId,
            String fullName,
            LocalDate workDate,
            OffsetDateTime checkInAt,
            OffsetDateTime checkOutAt,
            String mark,
            BigDecimal workUnits,
            String source) {}

    public record Leave(long id,
            long employeeId,
            String kind,
            OffsetDateTime fromAt,
            OffsetDateTime toAt,
            String reason,
            String status,
            String approveNote) {}

    public record Plan(long id,
            String code,
            String name,
            long priceMonth,
            long priceYear,
            Integer maxEmployees,
            Integer maxActiveEvents,
            Integer maxParticipantsPerEvent,
            int smsPerMonth) {}

    public record Balance(int smsBalance,
            Long planId,
            LocalDate endDate,
            Integer maxEmployees,
            Integer maxActiveEvents,
            Integer maxParticipantsPerEvent,
            int employees,
            int activeEvents) {}

    public record Checkout(long id,
            String code,
            long totalAmount,
            String method,
            String checkoutUrl) {}

    public record Payment(long id,
            long orderId,
            String code,
            String kind,
            String method,
            long amount,
            String status,
            OffsetDateTime paidAt,
            OffsetDateTime expiresAt) {}

    public record Invoice(long id,
            long orderId,
            String invoiceSeries,
            String invoiceNo,
            String buyerName,
            String buyerTaxCode,
            long amount,
            long vatAmount,
            long totalAmount,
            String status,
            String fileUrl) {}
}
