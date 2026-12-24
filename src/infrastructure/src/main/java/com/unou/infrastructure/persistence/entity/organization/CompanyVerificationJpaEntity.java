package com.unou.infrastructure.persistence.entity.organization;

import com.fasterxml.jackson.databind.JsonNode;
import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationRoundStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity @Table(name="org_company_verification", uniqueConstraints=@UniqueConstraint(name="org_company_verification_company_id_round_no_key", columnNames={"company_id","round_no"}))
@Getter @Setter @NoArgsConstructor
public class CompanyVerificationJpaEntity extends AuditableJpaEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="company_id", nullable=false) private CompanyJpaEntity company;
    @Column(name="round_no", nullable=false) private Short roundNo;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=10) private VerificationRoundStatus status = VerificationRoundStatus.DRAFT;
    @Column(name="current_step", nullable=false) private Short currentStep = 1;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="snapshot", columnDefinition="jsonb") private JsonNode snapshot;
    @Column(name="submitted_by") private Long submittedBy;
    @Column(name="submitted_at") private Instant submittedAt;
    @Column(name="reviewed_by") private Long reviewedBy;
    @Column(name="reviewed_at") private Instant reviewedAt;
    @Column(name="reject_reason", length=500) private String rejectReason;
}
