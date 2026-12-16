package com.unou.application.dto.command;

import java.time.*;
import java.math.BigDecimal;

public final class OrganizationCommands {
    private OrganizationCommands() {}

    public record Profile(String slug,
            String name,
            String taxCode,
            String hotline,
            String email,
            String address,
            String logoUrl,
            String description,
            Long actorUserId) {}

    public record DocumentForm(String kind,
            String fileUrl,
            LocalDate expiryDate,
            Long actorUserId) {}

    public record Decision(Boolean approved,
            String note,
            Long actorUserId) {}

    public record SettingForm(String kind,
            String code,
            String name) {}

    public record Invite(String code,
            String fullName,
            String phone,
            String email,
            String role,
            Long departmentId,
            Long positionId) {}

    public record Acceptance(String token,
            Long actorUserId) {}

    public record ChangeEmployee(String role,
            String status,
            Long departmentId,
            Long positionId) {}

    public record Assignment(Long employeeId,
            String kind,
            String title,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            Long eventId,
            Long roleId) {}

    public record PolicyForm(LocalTime workStart,
            LocalTime workEnd,
            Integer breakMinutes,
            Integer lateGraceMinutes,
            String workdays,
            BigDecimal tourDayUnits) {}

    public record Punch(String action) {}

    public record Correction(LocalDate workDate,
            String mark,
            String reason) {}

    public record LeaveForm(String kind,
            OffsetDateTime fromAt,
            OffsetDateTime toAt,
            String reason) {}

    public record Review(Boolean approved,
            Long approverId,
            String note) {}

    public record Purchase(String method,
            Long planId,
            String cycle,
            Integer smsQty) {}

    public record Settlement(String transactionId,
            Long amount) {}

    public record Issue(String series,
            String number,
            String fileUrl) {}
}
