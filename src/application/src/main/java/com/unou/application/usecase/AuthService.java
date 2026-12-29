package com.unou.application.usecase;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.exception.InvalidCredentialsException;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.AccountAlreadyExistsException;
import com.unou.application.port.in.AuthUseCase;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.dto.command.AuthOtpPurpose;
import com.unou.application.dto.command.EmailTemplateCode;
import com.unou.application.dto.command.OtpFlow;
import com.unou.application.dto.command.OtpTarget;
import com.unou.application.dto.result.OtpRequestResult;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.exception.SocialAuthenticationException;
import com.unou.application.exception.SocialIdentityConflictException;
import com.unou.application.port.out.SocialTokenVerifierPort;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.util.List;
import java.util.Locale;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public class AuthService implements AuthUseCase {
    private static final long ACCESS_TOKEN_TTL_SECONDS = 3600;
    private static final long REFRESH_TOKEN_TTL_SECONDS = 2_592_000;
    private final AuthPort auth;
    private final AccessTokenPort tokens;
    private final OtpDispatcher otp;
    private final SocialTokenVerifierPort socialTokens;

    public AuthService(AuthPort auth, AccessTokenPort tokens, OtpDispatcher otp, SocialTokenVerifierPort socialTokens) {
        this.auth = auth; this.tokens = tokens; this.otp = otp; this.socialTokens = socialTokens;
    }

    @Override
    public AuthResult.Account me(long userId) {
        var user = auth.findById(userId).orElseThrow(InvalidCredentialsException::new);
        return user.publicAccount();
    }

    @Override
    public OtpRequestResult requestCustomerOtp(String phone, String email, AuthOtpPurpose purpose, String ip) {
        var target = OtpTarget.of(phone, email);
        otp.requireEnabled(OtpFlow.CUSTOMER, target.channel());
        var existing = findAccount(target);
        if (purpose == AuthOtpPurpose.REGISTER && existing.isPresent()) throw new AccountAlreadyExistsException();
        if (purpose == AuthOtpPurpose.LOGIN && existing.isEmpty()) return new OtpRequestResult(otp.ttlSeconds(), target.channel(), null);
        if (existing.isPresent() && !"CUSTOMER".equals(existing.get().accountType())) throw new InvalidCredentialsException();
        String template = purpose == AuthOtpPurpose.REGISTER ? EmailTemplateCode.OTP_REGISTER : EmailTemplateCode.OTP_LOGIN;
        return issueOtp(target, purpose.name(), ip, template);
    }

    @Override
    public AuthResult verifyCustomerOtp(String phone, String email, String code, AuthOtpPurpose purpose, String fullName,
                                        String platform, String deviceName, String ip, String userAgent) {
        var target = OtpTarget.of(phone, email);
        otp.requireEnabled(OtpFlow.CUSTOMER, target.channel());
        if (purpose == AuthOtpPurpose.REGISTER && (fullName == null || fullName.isBlank()))
            throw new ApplicationException("Họ tên không được để trống");
        var challenge = validOtp(target, purpose.name(), code);
        auth.consumeOtp(challenge.id());
        var account = findAccount(target).orElse(null);
        if (purpose == AuthOtpPurpose.REGISTER) {
            if (account != null) throw new AccountAlreadyExistsException();
            account = target.isEmail()
                    ? auth.createEmailAccount(target.address(), fullName.strip())
                    : auth.createPhoneAccount(target.address(), fullName.strip());
        } else if (account == null || !"CUSTOMER".equals(account.accountType()) || !"ACTIVE".equals(account.status())) {
            throw new InvalidCredentialsException();
        } else if (target.isEmail()) {
            auth.markEmailVerified(account.id());
        }
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    @Override
    public OtpRequestResult requestAdminOtp(String phone, String email, String ip) {
        var target = OtpTarget.of(phone, email);
        otp.requireEnabled(OtpFlow.ADMIN, target.channel());
        var account = findAccount(target).orElseThrow(InvalidCredentialsException::new);
        if (!isAdminPortalAccount(account.accountType())) throw new InvalidCredentialsException();
        return issueOtp(target, "LOGIN", ip, EmailTemplateCode.OTP_LOGIN);
    }

    @Override
    public AuthResult verifyAdminOtp(String phone, String email, String code, String platform, String deviceName,
                                     String ip, String userAgent) {
        var target = OtpTarget.of(phone, email);
        otp.requireEnabled(OtpFlow.ADMIN, target.channel());
        var challenge = validOtp(target, "LOGIN", code);
        var account = findAccount(target).orElseThrow(InvalidCredentialsException::new);
        if (!isAdminPortalAccount(account.accountType()) || !"ACTIVE".equals(account.status())) throw new InvalidCredentialsException();
        auth.consumeOtp(challenge.id());
        if (target.isEmail()) auth.markEmailVerified(account.id());
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    private java.util.Optional<AuthPort.UserCredential> findAccount(OtpTarget target) {
        return target.isEmail() ? auth.findByEmail(target.address()) : auth.findByPhone(target.address());
    }

    private OtpRequestResult issueOtp(OtpTarget target, String purpose, String ip, String emailTemplate) {
        Instant now = Instant.now();
        if (auth.countOtpRequests(target, ip, now.minusSeconds(600)) >= 5)
            throw new ApplicationException("Đã vượt quá số lần yêu cầu mã xác thực, vui lòng thử lại sau");
        String code = otp.newCode();
        auth.createOtp(target, purpose, auth.hashPassword(code), now.plusSeconds(otp.ttlSeconds()), ip);
        String developmentCode = otp.send(target, code, emailTemplate, java.util.Map.of());
        return new OtpRequestResult(otp.ttlSeconds(), target.channel(), developmentCode);
    }

    private AuthPort.OtpChallenge validOtp(OtpTarget target, String purpose, String code) {
        var challenge = auth.latestOtp(target, purpose, Instant.now()).orElseThrow(InvalidCredentialsException::new);
        if (challenge.attempts() >= challenge.maxAttempts() || !auth.matchesPassword(code, challenge.codeHash())) {
            auth.incrementOtpAttempts(challenge.id());
            throw new InvalidCredentialsException();
        }
        return challenge;
    }

    @Override
    public AuthResult refresh(String refreshToken, String expectedAccountType) {
        var session = auth.activeSession(hashToken(refreshToken), Instant.now()).orElseThrow(InvalidCredentialsException::new);
        var user = auth.findById(session.userId()).orElseThrow(InvalidCredentialsException::new);
        boolean wrongAccountType = "ADMIN_PORTAL".equals(expectedAccountType)
                ? !isAdminPortalAccount(user.accountType()) : !expectedAccountType.equals(user.accountType());
        if (!"ACTIVE".equals(user.status()) || !session.accountType().equals(user.accountType()) || wrongAccountType)
            throw new InvalidCredentialsException();
        String replacement = tokens.newRefreshToken();
        auth.rotateSession(session.id(), hashToken(replacement), Instant.now().plusSeconds(REFRESH_TOKEN_TTL_SECONDS));
        return new AuthResult(tokens.issue(user.id(), user.accountType(), ACCESS_TOKEN_TTL_SECONDS), replacement,
                "Bearer", ACCESS_TOKEN_TTL_SECONDS, user.publicAccount());
    }

    @Override
    public void logout(String refreshToken, String expectedAccountType) {
        auth.activeSession(hashToken(refreshToken), Instant.now())
                .filter(session -> "ADMIN_PORTAL".equals(expectedAccountType)
                        ? isAdminPortalAccount(session.accountType()) : expectedAccountType.equals(session.accountType()))
                .ifPresent(session -> auth.revokeSession(session.id()));
    }

    // --- Đăng nhập mạng xã hội ---

    @Override
    public AuthResult loginCustomerWithSocial(SocialProvider provider, String token, String platform, String deviceName,
                                              String ip, String userAgent) {
        var profile = verifySocial(provider, token);
        var account = auth.findByIdentity(provider, profile.providerUid()).orElse(null);
        if (account == null) {
            if (profile.email() == null)
                throw new ApplicationException("Tài khoản %s chưa có email. Hãy đăng nhập bằng số điện thoại.".formatted(provider.label()));
            // Không tự gộp theo email: email trong hệ thống chưa được xác minh, gộp sẽ cho phép chiếm tài khoản.
            if (auth.emailInUse(profile.email()))
                throw new SocialIdentityConflictException(("Email %s đã có tài khoản. Hãy đăng nhập bằng số điện thoại "
                        + "rồi liên kết %s trong phần cài đặt tài khoản.").formatted(profile.email(), provider.label()));
            account = auth.createSocialAccount(profile);
        } else {
            if (!"CUSTOMER".equals(account.accountType()))
                throw new SocialAuthenticationException("Tài khoản %s này dùng cho cổng quản trị, không dùng để đăng nhập cổng khách."
                        .formatted(provider.label()));
            requireActive(account);
            auth.touchIdentity(profile);
        }
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    @Override
    public AuthResult loginAdminWithSocial(SocialProvider provider, String token, String platform, String deviceName,
                                           String ip, String userAgent) {
        var profile = verifySocial(provider, token);
        var account = auth.findByIdentity(provider, profile.providerUid())
                .filter(a -> isAdminPortalAccount(a.accountType()))
                .orElseThrow(() -> new SocialAuthenticationException(("Tài khoản %s này chưa liên kết với tài khoản quản trị nào. "
                        + "Hãy đăng nhập bằng số điện thoại rồi liên kết trong phần cài đặt.").formatted(provider.label())));
        requireActive(account);
        auth.touchIdentity(profile);
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    @Override
    public List<LinkedIdentityResult> socialIdentities(long userId) {
        return auth.socialIdentities(userId);
    }

    @Override
    public List<LinkedIdentityResult> linkSocialIdentity(long userId, SocialProvider provider, String token) {
        auth.findById(userId).orElseThrow(InvalidCredentialsException::new);
        var profile = verifySocial(provider, token);
        var owner = auth.findByIdentity(provider, profile.providerUid());
        if (owner.isPresent()) {
            if (owner.get().id() != userId)
                throw new SocialIdentityConflictException("Tài khoản %s này đã liên kết với một tài khoản Unou khác.".formatted(provider.label()));
            auth.touchIdentity(profile);   // đã liên kết với chính user này: coi như thành công
            return auth.socialIdentities(userId);
        }
        if (auth.socialIdentities(userId).stream().anyMatch(i -> i.provider() == provider))
            throw new SocialIdentityConflictException("Bạn đã liên kết một tài khoản %s khác. Hãy huỷ liên kết tài khoản cũ trước."
                    .formatted(provider.label()));
        auth.linkIdentity(userId, profile);
        return auth.socialIdentities(userId);
    }

    @Override
    public void unlinkSocialIdentity(long userId, SocialProvider provider) {
        var user = auth.findById(userId).orElseThrow(InvalidCredentialsException::new);
        var linked = auth.socialIdentities(userId);
        if (linked.stream().noneMatch(i -> i.provider() == provider)) return;   // idempotent
        var flow = "CUSTOMER".equals(user.accountType()) ? OtpFlow.CUSTOMER : OtpFlow.ADMIN;
        boolean emailLogin = user.email() != null && otp.channels(flow).contains(com.unou.application.dto.command.OtpChannel.EMAIL);
        boolean hasOtherLogin = user.phone() != null || emailLogin || linked.stream().anyMatch(i -> i.provider() != provider);
        if (!hasOtherLogin)
            throw new ApplicationException("Không thể huỷ liên kết vì đây là cách đăng nhập duy nhất của tài khoản. "
                    + "Hãy bổ sung số điện thoại hoặc email trước.");
        auth.unlinkIdentity(userId, provider);
    }

    private SocialProfile verifySocial(SocialProvider provider, String token) {
        if (provider == null) throw new ApplicationException("Chọn nhà cung cấp đăng nhập");
        if (token == null || token.isBlank()) throw new SocialAuthenticationException("Thiếu token đăng nhập " + provider.label());
        var p = socialTokens.verify(provider, token.strip());
        if (p.provider() != provider || p.providerUid() == null || p.providerUid().isBlank())
            throw new SocialAuthenticationException("Phiên đăng nhập %s không hợp lệ".formatted(provider.label()));
        String email = p.email() == null || p.email().isBlank() ? null : p.email().strip().toLowerCase(Locale.ROOT);
        String name;
        if (p.displayName() != null && !p.displayName().isBlank()) name = p.displayName().strip();
        else if (email != null && email.indexOf('@') > 0) name = email.substring(0, email.indexOf('@'));
        else name = "Người dùng " + provider.label();
        if (name.length() > 120) name = name.substring(0, 120);   // sys_user.full_name varchar(120)
        return new SocialProfile(provider, p.providerUid(), email, email != null && p.emailVerified(), name, p.avatarUrl());
    }

    private void requireActive(AuthPort.UserCredential account) {
        if (!"ACTIVE".equals(account.status())) throw new SocialAuthenticationException("Tài khoản đã bị khoá hoặc ngừng hoạt động.");
    }

    private AuthResult session(AuthResult.Account account, String platform, String deviceName, String ip, String userAgent) {
        String refreshToken = tokens.newRefreshToken();
        Instant expiresAt = Instant.now().plusSeconds(REFRESH_TOKEN_TTL_SECONDS);
        auth.createSession(account.id(), hashToken(refreshToken), platform, deviceName, ip, userAgent, expiresAt);
        return new AuthResult(tokens.issue(account.id(), account.accountType(), ACCESS_TOKEN_TTL_SECONDS), refreshToken,
                "Bearer", ACCESS_TOKEN_TTL_SECONDS, account);
    }

    private String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private boolean isAdminPortalAccount(String accountType) {
        return "SUPER_ADMIN".equals(accountType) || "BUSINESS_OWNER".equals(accountType) || "INDIVIDUAL".equals(accountType);
    }
}
