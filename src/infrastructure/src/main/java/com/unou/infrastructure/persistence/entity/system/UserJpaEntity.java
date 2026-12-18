package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.AccountType;
import com.unou.infrastructure.persistence.entity.system.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Tài khoản đăng nhập (số điện thoại + OTP, hoặc Google/Facebook/Zalo). */
@Entity
@Table(name = "sys_user")
@Getter
@Setter
@NoArgsConstructor
public class UserJpaEntity extends AuditableJpaEntity {

    /** Trống khi đăng nhập mạng xã hội và chưa bổ sung số điện thoại. */
    @Column(name = "phone", unique = true, length = 20)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 10)
    private AccountType accountType = AccountType.PERSONAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
