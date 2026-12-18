package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.DevicePlatform;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_device_token", indexes=@Index(name="ix_sys_device_token_user", columnList="user_id, revoked_at"))
@Getter @Setter @NoArgsConstructor
public class DeviceTokenJpaEntity extends AuditableJpaEntity {
    @Column(name="user_id", nullable=false) private Long userId;
    @Enumerated(EnumType.STRING) @Column(name="platform", nullable=false, length=8) private DevicePlatform platform;
    @Column(name="token", nullable=false, unique=true, length=500) private String token;
    @Column(name="last_seen_at") private Instant lastSeenAt;
    @Column(name="revoked_at") private Instant revokedAt;
}
