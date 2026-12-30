package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.util.Arrays;
import java.util.List;
import com.unou.infrastructure.persistence.entity.system.UserJpaEntity;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;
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
import com.unou.infrastructure.persistence.entity.system.enums.OtpDeliveryChannel;
import com.unou.application.dto.command.OtpTarget;
import com.unou.application.exception.ApplicationException;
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
    private final CompanyJpaRepository companies;
    private final OtpJpaRepository otps;
    private final UserIdentityJpaRepository identities;
    private final SessionJpaRepository sessions;
    private final SystemRoleJpaRepository roles;
    private final UserRoleJpaRepository userRoles;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override public Optional<UserCredential> findByPhone(String phone) { return users.findByPhone(phone).map(this::credential); }
    @Override public Optional<UserCredential> findById(long id) { return users.findById(id).map(this::credential); }
    @Override public Optional<UserCredential> findByEmail(String email) {
        var matches = users.findAllByEmailIgnoreCase(email);
        if (matches.size() > 1) throw new ApplicationException("Email đang gắn với nhiều tài khoản, vui lòng liên hệ hỗ trợ");
        return matches.stream().findFirst().map(this::credential);
    }

    @Override public String hashPassword(String rawPassword) { return encoder.encode(rawPassword); }
    @Override public boolean matchesPassword(String rawPassword, String encodedPassword) { return encodedPassword != null && encoder.matches(rawPassword, encodedPassword); }
    @Override public void recordLogin(long userId) {
        var user = users.findById(userId).orElseThrow();
        user.setLastLoginAt(Instant.now());
        // Tài khoản Google/Facebook chưa có số điện thoại: không đánh dấu số đã xác minh.
        if (user.getPhone() != null && user.getPhoneVerifiedAt() == null) user.setPhoneVerifiedAt(Instant.now());
        users.save(user);
    }

    @Override public long countOtpRequests(OtpTarget target, String ip, Instant since) {
        return target.isEmail()
                ? otps.countByEmailAndIpAndCreatedAtAfter(target.address(), parseIp(ip), since)
                : otps.countByPhoneAndIpAndCreatedAtAfter(target.address(), parseIp(ip), since);
    }

    @Override
    public void createOtp(OtpTarget target, String purpose, String codeHash, Instant expiresAt, String ip) {
        var otp = new OtpJpaEntity();
        if (target.isEmail()) { otp.setEmail(target.address()); otp.setChannel(OtpDeliveryChannel.EMAIL); }
        else { otp.setPhone(target.address()); otp.setChannel(OtpDeliveryChannel.SMS); }
        otp.setPurpose(OtpPurpose.valueOf(purpose));
        otp.setCodeHash(codeHash); otp.setExpiresAt(expiresAt); otp.setIp(parseIp(ip));
        otps.save(otp);
    }

    @Override
    public Optional<OtpChallenge> latestOtp(OtpTarget target, String purpose, Instant now) {
        var p = OtpPurpose.valueOf(purpose);
        var found = target.isEmail()
                ? otps.findFirstByEmailAndPurposeAndConsumedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(target.address(), p, now)
                : otps.findFirstByPhoneAndPurposeAndConsumedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(target.address(), p, now);
        return found.map(o -> new OtpChallenge(o.getId(), o.getCodeHash(), o.getAttempts(), o.getMaxAttempts(), o.getExpiresAt()));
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
    @Transactional
    public UserCredential createEmailAccount(String email, String fullName) {
        var user = new UserJpaEntity(); user.setEmail(email); user.setFullName(fullName);
        user.setAccountType(AccountType.CUSTOMER); user.setEmailVerifiedAt(Instant.now());
        var saved = users.saveAndFlush(user);
        var identity = new UserIdentityJpaEntity(); identity.setUserId(saved.getId());
        identity.setProvider(IdentityProvider.EMAIL); identity.setProviderUid(email); identity.setEmail(email);
        identities.save(identity);
        assignRole(saved.getId(), "CUSTOMER");
        return credential(saved);
    }

    @Override
    @Transactional
    public void markEmailVerified(long userId) {
        users.findById(userId).filter(u -> u.getEmailVerifiedAt() == null).ifPresent(u -> u.setEmailVerifiedAt(Instant.now()));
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

    // --- Đăng nhập mạng xã hội ---

    private static final List<IdentityProvider> SOCIAL_PROVIDERS =
            Arrays.stream(SocialProvider.values()).map(p -> IdentityProvider.valueOf(p.name())).toList();

    @Override
    public Optional<UserCredential> findByIdentity(SocialProvider provider, String providerUid) {
        return identities.findByProviderAndProviderUid(IdentityProvider.valueOf(provider.name()), providerUid)
                .flatMap(identity -> users.findById(identity.getUserId())).map(this::credential);
    }

    @Override public boolean emailInUse(String email) { return users.existsByEmailIgnoreCase(email); }

    @Override
    @Transactional
    public UserCredential createSocialAccount(SocialProfile profile) {
        var user = new UserJpaEntity(); user.setEmail(profile.email()); user.setFullName(profile.displayName());
        user.setAvatarUrl(fitUrl(profile.avatarUrl())); user.setAccountType(AccountType.CUSTOMER);
        if (profile.emailVerified()) user.setEmailVerifiedAt(Instant.now());
        var saved = users.saveAndFlush(user);
        identities.save(newIdentity(saved.getId(), profile));
        assignRole(saved.getId(), "CUSTOMER");
        return credential(saved);
    }

    @Override
    @Transactional
    public void linkIdentity(long userId, SocialProfile profile) {
        identities.save(newIdentity(userId, profile));
    }

    @Override
    @Transactional
    public void touchIdentity(SocialProfile profile) {
        identities.findByProviderAndProviderUid(IdentityProvider.valueOf(profile.provider().name()), profile.providerUid())
                .ifPresent(identity -> {
                    identity.setEmail(profile.email()); identity.setDisplayName(profile.displayName());
                    identity.setAvatarUrl(fitUrl(profile.avatarUrl())); identity.setLastUsedAt(Instant.now());
                    identities.save(identity);
                });
    }

    @Override
    public List<LinkedIdentityResult> socialIdentities(long userId) {
        return identities.findByUserIdAndProviderInOrderByCreatedAtAsc(userId, SOCIAL_PROVIDERS).stream()
                .map(i -> new LinkedIdentityResult(SocialProvider.valueOf(i.getProvider().name()), i.getEmail(),
                        i.getDisplayName(), i.getCreatedAt(), i.getLastUsedAt()))
                .toList();
    }

    @Override
    @Transactional
    public boolean unlinkIdentity(long userId, SocialProvider provider) {
        return identities.deleteByUserIdAndProvider(userId, IdentityProvider.valueOf(provider.name())) > 0;
    }

    private UserIdentityJpaEntity newIdentity(long userId, SocialProfile profile) {
        var identity = new UserIdentityJpaEntity(); identity.setUserId(userId);
        identity.setProvider(IdentityProvider.valueOf(profile.provider().name())); identity.setProviderUid(profile.providerUid());
        identity.setEmail(profile.email()); identity.setDisplayName(profile.displayName());
        identity.setAvatarUrl(fitUrl(profile.avatarUrl())); identity.setLastUsedAt(Instant.now());
        identity.setCreatedBy(userId);
        return identity;
    }

    /** avatar_url là varchar(500); URL dài hơn (thường gặp ở Facebook) cắt đi sẽ hỏng nên bỏ qua. */
    private static String fitUrl(String url) { return url == null || url.length() > 500 ? null : url; }

    private java.net.InetAddress parseIp(String ip) {
        if (ip == null || ip.isBlank()) return null;
        try { return java.net.InetAddress.getByName(ip); }
        catch (java.net.UnknownHostException e) { return null; }
    }
    private UserCredential credential(UserJpaEntity user) {
        Long companyId = user.getAccountType() == AccountType.BUSINESS_OWNER
                ? companies.findFirstByOwnerUserIdOrderByIdAsc(user.getId()).map(company -> company.getId()).orElse(null)
                : null;
        return new UserCredential(user.getId(), user.getPhone(), user.getEmail(), user.getFullName(), user.getAccountType().name(), companyId, user.getPasswordHash(), user.getStatus().name());
    }
    private void assignRole(long userId, String code) {
        var role = roles.findByCode(code).orElseThrow(() -> new IllegalStateException("Missing system role " + code));
        var link = new UserRoleJpaEntity(); link.setUserId(userId); link.setRoleId(role.getId()); userRoles.save(link);
    }
}
