package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyDocumentKind;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyDocumentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** Giấy tờ xác minh: đăng ký kinh doanh, giấy phép lữ hành… */
@Entity
@Table(name = "org_company_document", indexes = {
        @Index(name = "ix_org_company_document_company", columnList = "company_id, kind")
})
@Getter
@Setter
@NoArgsConstructor
public class CompanyDocumentJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 16)
    private CompanyDocumentKind kind;

    /** Số giấy tờ. */
    @Column(name = "doc_no", length = 50)
    private String docNo;

    @Column(name = "issued_date")
    private LocalDate issuedDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "verification_id") private Long verificationId;
    @Column(name = "file_id") private Long fileId;

    @Column(name = "file_name", length = 250)
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private CompanyDocumentStatus status = CompanyDocumentStatus.PENDING;

    /** sys_user(id): người duyệt. */
    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "review_note", length = 500)
    private String reviewNote;
}
