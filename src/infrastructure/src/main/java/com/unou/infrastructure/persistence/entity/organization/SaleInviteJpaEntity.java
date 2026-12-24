package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.SaleInviteStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="org_sale_invite")
@Getter @Setter @NoArgsConstructor
public class SaleInviteJpaEntity extends AuditableJpaEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="company_id", nullable=false) private CompanyJpaEntity company;
    @Column(name="code", nullable=false, unique=true, length=20) private String code;
    @Column(name="commission_percent", precision=5, scale=2) private BigDecimal commissionPercent;
    @Column(name="max_uses") private Integer maxUses;
    @Column(name="used_count", nullable=false) private Integer usedCount = 0;
    @Column(name="expires_at") private Instant expiresAt;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=10) private SaleInviteStatus status = SaleInviteStatus.ACTIVE;
}
