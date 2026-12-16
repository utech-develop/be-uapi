package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Vai trò trong sự kiện: Trưởng đoàn, HDV chính, Hậu cần… */
@Entity
@Table(name = "org_event_role", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_event_role_code", columnNames = {"company_id", "code"})
})
@Getter
@Setter
@NoArgsConstructor
public class EventRoleJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    /** Mã màu hiển thị, dạng #RRGGBB. */
    @Column(name = "color", length = 7)
    private String color;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
