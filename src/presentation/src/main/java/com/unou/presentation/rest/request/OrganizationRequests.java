package com.unou.presentation.rest.request;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.unou.presentation.validation.HttpsUrl;
import com.unou.presentation.validation.StrictJson;
import com.unou.application.dto.command.OrganizationCommands.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;

public final class OrganizationRequests {
    private OrganizationRequests() {}

    public record ProfileRequest(
            @NotBlank @Pattern(regexp="[a-z0-9]+(-[a-z0-9]+)*") @Size(max=80) String slug,
            @NotBlank @Size(max=200) String name,
            @Pattern(regexp="(?=.{8,20}$)[0-9]{8,20}(-[0-9]+)?") String taxCode,
            @NotBlank @Pattern(regexp="[+]?[0-9]{8,15}") String hotline,
            @Email @Size(max=200) String email,
            @Size(max=300) String address,
            @Size(max=500) @HttpsUrl String logoUrl,
            @Size(max=4000) String description,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long actorUserId) {
        public Profile command() {
            return new Profile(slug, name, taxCode, hotline, email, address, logoUrl, description, actorUserId);
        }
    }

    public record DocumentFormRequest(
            @NotBlank @Pattern(regexp="BUSINESS_REG|TRAVEL_LICENSE|OWNER_ID|OTHER") String kind,
            @NotBlank @Size(max=500) @HttpsUrl String fileUrl,
            @Future LocalDate expiryDate,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long actorUserId) {
        public DocumentForm command() {
            return new DocumentForm(kind, fileUrl, expiryDate, actorUserId);
        }
    }

    public record DecisionRequest(
            @JsonDeserialize(using = StrictJson.BooleanValue.class)
            @NotNull Boolean approved,
            @Size(max=500) String note,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long actorUserId) {
        public Decision command() {
            return new Decision(approved, note, actorUserId);
        }
    }

    public record SettingFormRequest(
            @NotBlank @Pattern(regexp="DEPARTMENT|POSITION|EVENT_ROLE") String kind,
            @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,30}") String code,
            @NotBlank @Size(max=120) String name) {
        public SettingForm command() {
            return new SettingForm(kind, code, name);
        }
    }

    public record InviteRequest(
            @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,30}") String code,
            @NotBlank @Size(max=120) String fullName,
            @NotBlank @Pattern(regexp="[+]?[0-9]{8,15}") String phone,
            @Email @Size(max=200) String email,
            @NotBlank @Pattern(regexp="MANAGER|OPERATOR|GUIDE") String role,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long departmentId,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long positionId) {
        public Invite command() {
            return new Invite(code, fullName, phone, email, role, departmentId, positionId);
        }
    }

    public record AcceptanceRequest(
            @NotBlank @Pattern(regexp="[a-f0-9]{32}") String token,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long actorUserId) {
        public Acceptance command() {
            return new Acceptance(token, actorUserId);
        }
    }

    public record ChangeEmployeeRequest(
            @NotBlank @Pattern(regexp="MANAGER|OPERATOR|GUIDE") String role,
            @NotBlank @Pattern(regexp="ACTIVE|ON_LEAVE|LOCKED|LEFT") String status,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long departmentId,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long positionId) {
        public ChangeEmployee command() {
            return new ChangeEmployee(role, status, departmentId, positionId);
        }
    }

    public record AssignmentRequest(
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long employeeId,
            @NotBlank @Pattern(regexp="EVENT|SHIFT|BUSY") String kind,
            @NotBlank @Size(max=200) String title,
            @NotNull OffsetDateTime startAt,
            @NotNull OffsetDateTime endAt,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long eventId,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long roleId) {
        public Assignment command() {
            return new Assignment(employeeId, kind, title, startAt, endAt, eventId, roleId);
        }
    }

    public record PolicyFormRequest(
            @NotNull LocalTime workStart,
            @NotNull LocalTime workEnd,
            @JsonDeserialize(using = StrictJson.IntValue.class)
            @NotNull @Min(0) @Max(720) Integer breakMinutes,
            @JsonDeserialize(using = StrictJson.IntValue.class)
            @NotNull @Min(0) @Max(180) Integer lateGraceMinutes,
            @NotBlank @Pattern(regexp="[1-7](,[1-7]){0,6}") String workdays,
            @NotNull @DecimalMin("0.1") @Digits(integer=1,fraction=1) BigDecimal tourDayUnits) {
        public PolicyForm command() {
            return new PolicyForm(workStart, workEnd, breakMinutes, lateGraceMinutes, workdays, tourDayUnits);
        }
    }

    public record PunchRequest(
            @NotBlank @Pattern(regexp="IN|OUT") String action) {
        public Punch command() {
            return new Punch(action);
        }
    }

    public record CorrectionRequest(
            @NotNull @PastOrPresent LocalDate workDate,
            @NotBlank @Pattern(regexp="X|H|M|T|P|V") String mark,
            @NotBlank @Size(max=500) String reason) {
        public Correction command() {
            return new Correction(workDate, mark, reason);
        }
    }

    public record LeaveFormRequest(
            @NotBlank @Pattern(regexp="LEAVE|LATE|EARLY|OVERTIME|REMOTE|CORRECTION") String kind,
            @NotNull OffsetDateTime fromAt,
            @NotNull OffsetDateTime toAt,
            @NotBlank @Size(max=500) String reason) {
        public LeaveForm command() {
            return new LeaveForm(kind, fromAt, toAt, reason);
        }
    }

    public record ReviewRequest(
            @JsonDeserialize(using = StrictJson.BooleanValue.class)
            @NotNull Boolean approved,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @Positive Long approverId,
            @Size(max=500) String note) {
        public Review command() {
            return new Review(approved, approverId, note);
        }
    }

    public record PurchaseRequest(
            @NotBlank @Pattern(regexp="VIETQR|CARD") String method,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @Positive Long planId,
            @Pattern(regexp="MONTH|YEAR") String cycle,
            @JsonDeserialize(using = StrictJson.IntValue.class)
            @Positive @Max(1000000) Integer smsQty) {
        public Purchase command() {
            return new Purchase(method, planId, cycle, smsQty);
        }
    }

    public record SettlementRequest(
            @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,100}") String transactionId,
            @JsonDeserialize(using = StrictJson.LongValue.class)
            @NotNull @PositiveOrZero Long amount) {
        public Settlement command() {
            return new Settlement(transactionId, amount);
        }
    }

    public record IssueRequest(
            @NotBlank @Size(max=20) String series,
            @NotBlank @Size(max=20) String number,
            @NotBlank @Size(max=500) @HttpsUrl String fileUrl) {
        public Issue command() {
            return new Issue(series, number, fileUrl);
        }
    }
}
