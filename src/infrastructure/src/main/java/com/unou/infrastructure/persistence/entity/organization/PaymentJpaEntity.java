package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.PaymentMethod;
import com.unou.infrastructure.persistence.entity.organization.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/** Giao dịch thanh toán của một đơn hàng. */
@Entity
@Table(name = "org_payment", indexes = {
        @Index(name = "ix_org_payment_order", columnList = "order_id")
})
@Getter
@Setter
@NoArgsConstructor
public class PaymentJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;

    /** Lưu sẵn để lọc. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 8)
    private PaymentMethod method;

    /** Cổng thanh toán, ngân hàng. */
    @Column(name = "provider", length = 30)
    private String provider;

    /** Mã giao dịch phía cổng. */
    @Column(name = "provider_txn_id", unique = true, length = 100)
    private String providerTxnId;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "paid_at")
    private Instant paidAt;

    /** sys_user(id): người đối soát tay, nếu có. */
    @Column(name = "confirmed_by")
    private Long confirmedBy;

    /** Dữ liệu gốc cổng gửi về (jsonb). */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw", columnDefinition = "jsonb")
    private String raw;
}
