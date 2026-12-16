package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Chức danh: Giám đốc, Điều hành tour, Hướng dẫn viên… */
@Entity
@Table(name = "org_position", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_position_code", columnNames = {"company_id", "code"})
})
@Getter
@Setter
@NoArgsConstructor
public class PositionJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
