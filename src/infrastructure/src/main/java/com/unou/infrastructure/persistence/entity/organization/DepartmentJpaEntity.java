package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Phòng ban, có thể lồng nhau. */
@Entity
@Table(name = "org_department", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_department_code", columnNames = {"company_id", "code"})
})
@Getter
@Setter
@NoArgsConstructor
public class DepartmentJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** Phòng ban cha. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private DepartmentJpaEntity parent;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /** Trưởng phòng. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private EmployeeJpaEntity manager;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
