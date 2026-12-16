package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.InviteStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Lời mời vào doanh nghiệp qua link hoặc SMS; phải có phone hoặc email. */
@Entity
@Table(name = "org_employee_invite")
@Getter
@Setter
@NoArgsConstructor
public class EmployeeInviteJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** Hồ sơ nhân viên tạo sẵn khi mời. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeJpaEntity employee;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    /** Mã trong link mời. */
    @Column(name = "token", nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private InviteStatus status = InviteStatus.PENDING;

    @Column(name = "accepted_at")
    private Instant acceptedAt;
}
