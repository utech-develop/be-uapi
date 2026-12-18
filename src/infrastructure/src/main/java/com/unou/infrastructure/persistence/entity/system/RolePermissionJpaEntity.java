package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_role_permission", uniqueConstraints=@UniqueConstraint(name="uq_sys_role_permission", columnNames={"role_id","permission_id"}))
@Getter @Setter @NoArgsConstructor
public class RolePermissionJpaEntity extends AuditableJpaEntity {
    @Column(name="role_id", nullable=false) private Long roleId;
    @Column(name="permission_id", nullable=false) private Long permissionId;
    @Column(name="own_only", nullable=false) private boolean ownOnly;
}
