package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.SignupAccountType;
import com.unou.infrastructure.persistence.entity.system.enums.SignupStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "sys_signup", indexes = @Index(name = "ix_sys_signup_phone", columnList = "phone, created_at"))
@Getter @Setter @NoArgsConstructor
public class SignupJpaEntity extends AuditableJpaEntity {
    @Enumerated(EnumType.STRING) @Column(name="account_type", nullable=false, length=20) private SignupAccountType accountType;
    @Column(name="phone", nullable=false, length=20) private String phone;
    @Column(name="full_name", nullable=false, length=120) private String fullName;
    @Column(name="email", length=200) private String email;
    @Column(name="company_name", length=200) private String companyName;
    @Enumerated(EnumType.STRING) @Column(name="company_type", length=16) private com.unou.infrastructure.persistence.entity.organization.enums.CompanyType companyType;
    @Column(name="invite_code", length=20) private String inviteCode;
    @Column(name="otp_id") private Long otpId;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=10) private SignupStatus status = SignupStatus.PENDING;
    @Column(name="user_id") private Long userId;
    @Column(name="company_id") private Long companyId;
    @Column(name="terms_accepted_at", nullable=false) private Instant termsAcceptedAt;
    @Column(name="ip", columnDefinition="inet") private java.net.InetAddress ip;
    @Column(name="user_agent", length=500) private String userAgent;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(name="completed_at") private Instant completedAt;
}
