package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.SystemScope;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_role")
@Getter @Setter @NoArgsConstructor
public class SystemRoleJpaEntity extends AuditableJpaEntity {
    @Column(name="code", nullable=false, unique=true, length=30) private String code;
    @Column(name="name", nullable=false, length=120) private String name;
    @Enumerated(EnumType.STRING) @Column(name="scope", nullable=false, length=8) private SystemScope scope;
    @Column(name="is_builtin", nullable=false) private boolean builtin = true;
    @Column(name="sort_order", nullable=false) private int sortOrder;
}
