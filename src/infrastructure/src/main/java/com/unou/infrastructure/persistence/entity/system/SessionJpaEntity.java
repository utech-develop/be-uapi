package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.DevicePlatform;
import jakarta.persistence.*;
import java.time.Instant;
import java.net.InetAddress;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_session", indexes=@Index(name="ix_sys_session_user", columnList="user_id, revoked_at"))
@Getter @Setter @NoArgsConstructor
public class SessionJpaEntity extends AuditableJpaEntity {
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="refresh_token_hash", nullable=false, unique=true, length=100) private String refreshTokenHash;
    @Enumerated(EnumType.STRING) @Column(name="platform", nullable=false, length=8) private DevicePlatform platform;
    @Column(name="device_name", length=200) private String deviceName;
    @JdbcTypeCode(SqlTypes.INET) @Column(name="ip", columnDefinition="inet") private InetAddress ip;
    @Column(name="user_agent", length=500) private String userAgent;
    @Column(name="active_company_id") private Long activeCompanyId;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(name="last_seen_at") private Instant lastSeenAt;
    @Column(name="revoked_at") private Instant revokedAt;
}
