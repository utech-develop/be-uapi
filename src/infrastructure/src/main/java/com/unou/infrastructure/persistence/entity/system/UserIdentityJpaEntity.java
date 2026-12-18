package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.IdentityProvider;
import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="sys_user_identity", uniqueConstraints=@UniqueConstraint(name="uq_sys_user_identity_provider", columnNames={"provider","provider_uid"}), indexes=@Index(name="ix_sys_user_identity_user", columnList="user_id"))
@Getter @Setter @NoArgsConstructor
public class UserIdentityJpaEntity extends AuditableJpaEntity {
    @Column(name="user_id", nullable=false) private Long userId;
    @Enumerated(EnumType.STRING) @Column(name="provider", nullable=false, length=10) private IdentityProvider provider;
    @Column(name="provider_uid", nullable=false, length=200) private String providerUid;
    @Column(name="email", length=200) private String email;
    @Column(name="display_name", length=200) private String displayName;
    @Column(name="avatar_url", length=500) private String avatarUrl;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="profile", columnDefinition="jsonb") private JsonNode profile;
    @Column(name="last_used_at") private Instant lastUsedAt;
}
