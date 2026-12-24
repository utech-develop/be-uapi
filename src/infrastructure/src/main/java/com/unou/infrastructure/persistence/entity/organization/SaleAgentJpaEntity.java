package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.SaleAgentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="org_sale_agent", uniqueConstraints=@UniqueConstraint(name="org_sale_agent_company_id_user_id_key", columnNames={"company_id","user_id"}))
@Getter @Setter @NoArgsConstructor
public class SaleAgentJpaEntity extends AuditableJpaEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="company_id", nullable=false) private CompanyJpaEntity company;
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="invite_id") private Long inviteId;
    @Column(name="commission_percent", precision=5, scale=2) private BigDecimal commissionPercent;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=10) private SaleAgentStatus status = SaleAgentStatus.ACTIVE;
    @Column(name="joined_at", nullable=false) private Instant joinedAt = Instant.now();
    @Column(name="ended_at") private Instant endedAt;
}
