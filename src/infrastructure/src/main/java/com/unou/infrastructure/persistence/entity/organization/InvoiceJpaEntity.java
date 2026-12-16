package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.InvoiceStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Hoá đơn VAT điện tử; một đơn hàng một hoá đơn. */
@Entity
@Table(name = "org_invoice", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_invoice_series_no", columnNames = {"invoice_series", "invoice_no"})
})
@Getter
@Setter
@NoArgsConstructor
public class InvoiceJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private OrderJpaEntity order;

    /** Ký hiệu. */
    @Column(name = "invoice_series", length = 20)
    private String invoiceSeries;

    /** Số hoá đơn. */
    @Column(name = "invoice_no", length = 20)
    private String invoiceNo;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "buyer_name", nullable = false, length = 250)
    private String buyerName;

    @Column(name = "buyer_tax_code", length = 20)
    private String buyerTaxCode;

    @Column(name = "buyer_address", length = 300)
    private String buyerAddress;

    /** Email nhận hoá đơn. */
    @Column(name = "buyer_email", length = 200)
    private String buyerEmail;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Column(name = "vat_amount", nullable = false)
    private Long vatAmount;

    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    /** Mã tra cứu bên nhà cung cấp hoá đơn. */
    @Column(name = "provider_ref", length = 100)
    private String providerRef;

    /** PDF hoá đơn. */
    @Column(name = "file_url", length = 500)
    private String fileUrl;
}
