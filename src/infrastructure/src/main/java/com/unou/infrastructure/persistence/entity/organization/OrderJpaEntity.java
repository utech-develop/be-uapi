package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.BillingCycle;
import com.unou.infrastructure.persistence.entity.organization.enums.OrderKind;
import com.unou.infrastructure.persistence.entity.organization.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** Đơn hàng: mua gói, gia hạn, mua thêm SMS. Ràng buộc: total_amount = amount + vat_amount. */
@Entity
@Table(name = "org_order", indexes = {
        @Index(name = "ix_org_order_company", columnList = "company_id, created_at DESC")
})
@Getter
@Setter
@NoArgsConstructor
public class OrderJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** Nội dung chuyển khoản. */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 12)
    private OrderKind kind;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private PlanJpaEntity plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "cycle", length = 6)
    private BillingCycle cycle;

    /** Số SMS mua thêm. */
    @Column(name = "sms_qty")
    private Integer smsQty;

    /** Đồng, chưa VAT. */
    @Column(name = "amount", nullable = false)
    private Long amount;

    /** Phần trăm. */
    @Column(name = "vat_rate", nullable = false, precision = 4, scale = 2)
    private BigDecimal vatRate = new BigDecimal("10");

    @Column(name = "vat_amount", nullable = false)
    private Long vatAmount;

    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private OrderStatus status = OrderStatus.PENDING;

    /** Hết hạn thanh toán. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "paid_at")
    private Instant paidAt;
}
