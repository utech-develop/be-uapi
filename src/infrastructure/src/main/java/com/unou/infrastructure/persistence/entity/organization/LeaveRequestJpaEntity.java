package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.LeaveRequestKind;
import com.unou.infrastructure.persistence.entity.organization.enums.LeaveRequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** Đơn từ: nghỉ phép, đi muộn, về sớm, làm thêm, sửa công. */
@Entity
@Table(name = "org_leave_request", indexes = {
        @Index(name = "ix_org_leave_request_pending", columnList = "company_id, status, from_at"),
        @Index(name = "ix_org_leave_request_employee", columnList = "employee_id, from_at")
})
@Getter
@Setter
@NoArgsConstructor
public class LeaveRequestJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeJpaEntity employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 12)
    private LeaveRequestKind kind;

    @Column(name = "from_at", nullable = false)
    private Instant fromAt;

    @Column(name = "to_at", nullable = false)
    private Instant toAt;

    /** Số ngày phép trừ. */
    @Column(name = "days", precision = 4, scale = 1)
    private BigDecimal days;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private LeaveRequestStatus status = LeaveRequestStatus.PENDING;

    /** Người duyệt (nhân viên). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private EmployeeJpaEntity approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "approve_note", length = 500)
    private String approveNote;
}
