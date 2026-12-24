package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.AdminUnitLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_admin_unit", uniqueConstraints=@UniqueConstraint(name="sys_admin_unit_code_key", columnNames="code"), indexes=@Index(name="ix_sys_admin_unit_parent", columnList="parent_id, sort_order"))
@Getter @Setter @NoArgsConstructor
public class AdminUnitJpaEntity extends AuditableJpaEntity {
    @Column(name="code", nullable=false, length=10) private String code;
    @Column(name="name", nullable=false, length=120) private String name;
    @Enumerated(EnumType.STRING) @Column(name="level", nullable=false, length=8) private AdminUnitLevel level;
    @Column(name="parent_id") private Long parentId;
    @Column(name="sort_order", nullable=false) private Integer sortOrder = 0;
    @Column(name="is_active", nullable=false) private Boolean active = true;
}
