package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.port.out.AuthPort;
import com.unou.infrastructure.persistence.entity.system.UserJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.AccountType;
import com.unou.infrastructure.persistence.repository.system.UserJpaRepository;
import com.unou.infrastructure.persistence.repository.system.OtpJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserIdentityJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SessionJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemRoleJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserRoleJpaRepository;
import com.unou.infrastructure.persistence.entity.system.UserRoleJpaEntity;
import com.unou.infrastructure.persistence.entity.system.SessionJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.DevicePlatform;
import com.unou.infrastructure.persistence.entity.system.OtpJpaEntity;
import com.unou.infrastructure.persistence.entity.system.UserIdentityJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.IdentityProvider;
import com.unou.infrastructure.persistence.entity.system.enums.OtpPurpose;
import java.util.Optional;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class AuthPersistenceAdapter implements AuthPort {
    private final UserJpaRepository users;
    private final OtpJpaRepository otps;
    private final UserIdentityJpaRepository identities;
    private final SessionJpaRepository sessions;
    private final SystemRoleJpaRepository roles;
    private final UserRoleJpaRepository userRoles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override public Optional<UserCredential> findByPhone(String phone) { return users.findByPhone(phone).map(this::credential); }
    @Override public Optional<UserCredential> findById(long id) { return users.findById(id).map(this::credential); }

    @Override public String hashPassword(String rawPassword) { return encoder.encode(rawPassword); }
    @Override public boolean matchesPassword(String rawPassword, String encodedPassword) { return encodedPassword != null && encoder.matches(rawPassword, encodedPassword); }
    @Override public void recordLogin(long userId) {
        var user = users.findById(userId).orElseThrow();
        user.setLastLoginAt(Instant.now());
        if (user.getPhoneVerifiedAt() == null) user.setPhoneVerifiedAt(Instant.now());
        users.save(user);
    }

    @Override public long countOtpRequests(String phone, String ip, Instant since) { return otps.countByPhoneAndIpAndCreatedAtAfter(phone, parseIp(ip), since); }

    @Override
    public void createOtp(String phone, String purpose, String codeHash, Instant expiresAt, String ip) {
        var otp = new OtpJpaEntity(); otp.setPhone(phone); otp.setPurpose(OtpPurpose.valueOf(purpose));
        otp.setCodeHash(codeHash); otp.setExpiresAt(expiresAt); otp.setIp(parseIp(ip));
        otps.save(otp);
    }

    @Override
    public Optional<OtpChallenge> latestOtp(String phone, String purpose, Instant now) {
        return otps.findFirstByPhoneAndPurposeAndConsumedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(phone, OtpPurpose.valueOf(purpose), now)
                .map(o -> new OtpChallenge(o.getId(), o.getCodeHash(), o.getAttempts(), o.getMaxAttempts(), o.getExpiresAt()));
    }

    @Override @Transactional
    public void incrementOtpAttempts(long id) { otps.incrementAttempts(id); }

    @Override @Transactional
    public void consumeOtp(long id) { otps.consume(id, Instant.now()); }

    @Override
    @Transactional
    public UserCredential createPhoneAccount(String phone, String fullName) {
        var user = new UserJpaEntity(); user.setPhone(phone); user.setFullName(fullName);
        user.setAccountType(AccountType.CUSTOMER); user.setPhoneVerifiedAt(Instant.now());
        var saved = users.saveAndFlush(user);
        var identity = new UserIdentityJpaEntity(); identity.setUserId(saved.getId());
        identity.setProvider(IdentityProvider.PHONE); identity.setProviderUid(phone);
        identities.save(identity);
        assignRole(saved.getId(), "CUSTOMER");
        return credential(saved);
    }

    @Override
    public void createSession(long userId, String refreshTokenHash, String platform, String deviceName, String ip,
                              String userAgent, Instant expiresAt) {
        var session = new SessionJpaEntity(); session.setUserId(userId); session.setRefreshTokenHash(refreshTokenHash);
        session.setPlatform(DevicePlatform.valueOf(platform)); session.setDeviceName(deviceName); session.setIp(parseIp(ip));
        session.setUserAgent(userAgent); session.setExpiresAt(expiresAt); session.setLastSeenAt(Instant.now());
        sessions.save(session);
    }

    @Override
    public Optional<SessionCredential> activeSession(String refreshTokenHash, Instant now) {
        return sessions.findFirstByRefreshTokenHashAndRevokedAtIsNullAndExpiresAtAfter(refreshTokenHash, now)
                .flatMap(s -> users.findById(s.getUserId()).map(u -> new SessionCredential(s.getId(), u.getId(), u.getAccountType().name())));
    }

    @Override
    public void rotateSession(long sessionId, String refreshTokenHash, Instant expiresAt) {
        var session = sessions.findById(sessionId).orElseThrow();
        session.setRefreshTokenHash(refreshTokenHash); session.setExpiresAt(expiresAt); session.setLastSeenAt(Instant.now());
        sessions.save(session);
    }

    @Override
    public void revokeSession(long sessionId) {
        var session = sessions.findById(sessionId).orElseThrow(); session.setRevokedAt(Instant.now()); sessions.save(session);
    }

    private java.net.InetAddress parseIp(String ip) {
        if (ip == null || ip.isBlank()) return null;
        try { return java.net.InetAddress.getByName(ip); }
        catch (java.net.UnknownHostException e) { return null; }
    }
    private UserCredential credential(UserJpaEntity user) {
        return new UserCredential(user.getId(), user.getPhone(), user.getFullName(), user.getAccountType().name(), user.getPasswordHash(), user.getStatus().name());
    }
    private void assignRole(long userId, String code) {
        var role = roles.findByCode(code).orElseThrow(() -> new IllegalStateException("Missing system role " + code));
        var link = new UserRoleJpaEntity(); link.setUserId(userId); link.setRoleId(role.getId()); userRoles.save(link);
    }
}
