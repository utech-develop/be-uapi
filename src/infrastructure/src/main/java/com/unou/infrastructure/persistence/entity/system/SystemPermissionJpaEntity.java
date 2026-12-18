package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_permission")
@Getter @Setter @NoArgsConstructor
public class SystemPermissionJpaEntity extends AuditableJpaEntity {
    @Column(name="code", nullable=false, unique=true, length=80) private String code;
    @Column(name="name", nullable=false, length=200) private String name;
    @Column(name="module", nullable=false, length=3) private String module;
    @Column(name="sort_order", nullable=false) private int sortOrder;
}
