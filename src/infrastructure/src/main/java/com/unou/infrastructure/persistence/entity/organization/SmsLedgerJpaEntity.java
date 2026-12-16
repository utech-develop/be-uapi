package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.SmsLedgerReason;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Sổ SMS: cộng khi tặng hoặc mua, trừ khi gửi. */
@Entity
@Table(name = "org_sms_ledger", indexes = {
        @Index(name = "ix_org_sms_ledger_company", columnList = "company_id, created_at DESC")
})
@Getter
@Setter
@NoArgsConstructor
public class SmsLedgerJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** Dương là cộng, âm là trừ; khác 0. */
    @Column(name = "change", nullable = false)
    private Integer change;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 12)
    private SmsLedgerReason reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private OrderJpaEntity order;

    /** Id tin nhắn ở sys_notification khi gửi. */
    @Column(name = "ref_id")
    private Long refId;

    /** Số dư sau dòng này. */
    @Column(name = "balance_after", nullable = false)
    private Integer balanceAfter;
}
