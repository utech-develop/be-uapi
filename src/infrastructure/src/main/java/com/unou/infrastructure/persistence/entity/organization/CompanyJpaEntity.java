package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.TravelLicenseType;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Doanh nghiệp, tổ chức dùng Unou; cũng dùng cho trang đơn vị lữ hành trên cổng. */
@Entity
@Table(name = "org_company", indexes = {
        @Index(name = "ix_org_company_verify", columnList = "verify_status, created_at")
})
@Getter
@Setter
@NoArgsConstructor
public class CompanyJpaEntity extends AuditableJpaEntity {

    /** Đường dẫn trang đơn vị lữ hành. */
    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    /** Tên giao dịch. */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /** Tên trên giấy phép kinh doanh. */
    @Column(name = "legal_name", length = 250)
    private String legalName;

    /** Mã số thuế. */
    @Column(name = "tax_code", unique = true, length = 20)
    private String taxCode;

    /** Số giấy phép lữ hành. */
    @Column(name = "travel_license_no", length = 50)
    private String travelLicenseNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "travel_license_type", length = 12)
    private TravelLicenseType travelLicenseType;

    @Column(name = "address", length = 300)
    private String address;

    @Column(name = "province", length = 120)
    private String province;

    @Column(name = "phone", length = 20)
    private String phone;

    /** Hiện trên cổng du lịch. */
    @Column(name = "hotline", length = 20)
    private String hotline;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "website", length = 300)
    private String website;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    /** Giới thiệu trên trang đơn vị lữ hành. */
    @Column(name = "intro", columnDefinition = "text")
    private String intro;

    /** sys_user(id): chủ tài khoản. */
    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;

    /** Xác minh giấy tờ. */
    @Enumerated(EnumType.STRING)
    @Column(name = "verify_status", nullable = false, length = 12)
    private VerificationStatus verificationStatus = VerificationStatus.UNVERIFIED;

    /** sys_user(id): quản trị Unou duyệt. */
    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    /** Lý do từ chối. */
    @Column(name = "verify_note", length = 500)
    private String verifyNote;

    /** Cache: số SMS còn, tính từ org_sms_ledger. */
    @Column(name = "sms_balance", nullable = false)
    private Integer smsBalance = 0;

    /** Quản trị khoá, mở. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private CompanyStatus status = CompanyStatus.ACTIVE;
}
