package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.OtpDeliveryChannel;
import com.unou.infrastructure.persistence.entity.system.enums.OtpPurpose;
import jakarta.persistence.*;
import java.time.Instant;
import java.net.InetAddress;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_otp", indexes={@Index(name="ix_sys_otp_phone", columnList="phone, created_at"), @Index(name="ix_sys_otp_ip", columnList="ip, created_at"), @Index(name="ix_sys_otp_email", columnList="email, created_at")})
@Getter @Setter @NoArgsConstructor
public class OtpJpaEntity extends AuditableJpaEntity {
    @Column(name="phone", length=20) private String phone;
    @Column(name="email", length=200) private String email;
    @Enumerated(EnumType.STRING) @Column(name="channel", nullable=false, length=6) private OtpDeliveryChannel channel = OtpDeliveryChannel.SMS;
    @Enumerated(EnumType.STRING) @Column(name="purpose", nullable=false, length=12) private OtpPurpose purpose;
    @Column(name="code_hash", nullable=false, length=100) private String codeHash;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(name="attempts", nullable=false) private short attempts;
    @Column(name="max_attempts", nullable=false) private short maxAttempts = 5;
    @Column(name="consumed_at") private Instant consumedAt;
    @JdbcTypeCode(SqlTypes.INET) @Column(name="ip", columnDefinition="inet") private InetAddress ip;
}
