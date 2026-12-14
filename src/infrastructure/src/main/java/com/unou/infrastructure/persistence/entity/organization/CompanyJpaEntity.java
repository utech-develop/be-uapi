package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Hồ sơ doanh nghiệp; cũng dùng cho trang đơn vị lữ hành trên cổng. */
@Entity
@Table(name = "org_company")
@Getter
@Setter
@NoArgsConstructor
public class CompanyJpaEntity extends AuditableJpaEntity {

    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "name", nullable = false, length = 250)
    private String name;

    @Column(name = "tax_code", length = 20)
    private String taxCode;

    @Column(name = "hotline", length = 20)
    private String hotline;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "address", length = 300)
    private String address;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    /** sys_user(id): chủ tài khoản. */
    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 10)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    /** sys_user(id): quản trị Unou duyệt. */
    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private CompanyStatus status = CompanyStatus.ACTIVE;
}
