package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Vai trò trong sự kiện do doanh nghiệp cấu hình: hướng dẫn viên, điều hành, hậu cần… */
@Entity
@Table(name = "org_event_role", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_event_role_name", columnNames = {"company_id", "name"})
})
@Getter
@Setter
@NoArgsConstructor
public class EventRoleJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
