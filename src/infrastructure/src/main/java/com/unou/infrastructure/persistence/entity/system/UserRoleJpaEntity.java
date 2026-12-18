package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_user_role", uniqueConstraints=@UniqueConstraint(name="uq_sys_user_role", columnNames={"user_id","role_id"}))
@Getter @Setter @NoArgsConstructor
public class UserRoleJpaEntity extends AuditableJpaEntity {
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="role_id", nullable=false) private Long roleId;
}
