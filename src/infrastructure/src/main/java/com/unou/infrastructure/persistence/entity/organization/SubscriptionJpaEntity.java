package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.BillingCycle;
import com.unou.infrastructure.persistence.entity.organization.enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Gói doanh nghiệp đang dùng và lịch sử đổi gói.
 * Mỗi doanh nghiệp chỉ một gói ở trạng thái TRIAL/ACTIVE/PAST_DUE
 * (unique index một phần uq_org_subscription_current, chỉ có trong migration).
 */
@Entity
@Table(name = "org_subscription")
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private PlanJpaEntity plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "cycle", nullable = false, length = 6)
    private BillingCycle cycle;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Column(name = "auto_renew", nullable = false)
    private Boolean autoRenew = true;

    /** Đơn hàng đã trả. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderJpaEntity order;
}
