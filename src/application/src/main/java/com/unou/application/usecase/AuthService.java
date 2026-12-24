package com.unou.application.usecase;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.exception.InvalidCredentialsException;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.AccountAlreadyExistsException;
import com.unou.application.port.in.AuthUseCase;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.port.out.OtpDeliveryPort;
import com.unou.application.dto.command.AuthOtpPurpose;
import com.unou.application.dto.result.OtpRequestResult;
import java.time.Instant;
import java.security.SecureRandom;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public class AuthService implements AuthUseCase {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{9,15}$");
    private static final long ACCESS_TOKEN_TTL_SECONDS = 3600;
    private static final long REFRESH_TOKEN_TTL_SECONDS = 2_592_000;
    private final AuthPort auth;
    private final AccessTokenPort tokens;
    private final OtpDeliveryPort otpDelivery;
    private final SecureRandom random = new SecureRandom();

    public AuthService(AuthPort auth, AccessTokenPort tokens, OtpDeliveryPort otpDelivery) {
        this.auth = auth; this.tokens = tokens; this.otpDelivery = otpDelivery;
    }

    @Override
    public AuthResult.Account me(long userId) {
        var user = auth.findById(userId).orElseThrow(InvalidCredentialsException::new);
        return user.publicAccount();
    }

    @Override
    public OtpRequestResult requestCustomerOtp(String phone, AuthOtpPurpose purpose, String ip) {
        String normalized = normalizePhone(phone);
        var existing = auth.findByPhone(normalized);
        if (purpose == AuthOtpPurpose.REGISTER && existing.isPresent()) throw new AccountAlreadyExistsException();
        if (purpose == AuthOtpPurpose.LOGIN && existing.isEmpty()) return new OtpRequestResult(300, null);
        if (existing.isPresent() && !"CUSTOMER".equals(existing.get().accountType())) throw new InvalidCredentialsException();
        return issueOtp(normalized, purpose.name(), ip);
    }

    @Override
    public AuthResult verifyCustomerOtp(String phone, String code, AuthOtpPurpose purpose, String fullName,
                                        String platform, String deviceName, String ip, String userAgent) {
        String normalized = normalizePhone(phone);
        if (purpose == AuthOtpPurpose.REGISTER && (fullName == null || fullName.isBlank()))
            throw new ApplicationException("Họ tên không được để trống");
        var challenge = validOtp(normalized, purpose.name(), code);
        auth.consumeOtp(challenge.id());
        var account = auth.findByPhone(normalized).orElse(null);
        if (purpose == AuthOtpPurpose.REGISTER) {
            if (account != null) throw new AccountAlreadyExistsException();
            account = auth.createPhoneAccount(normalized, fullName.strip());
        } else if (account == null || !"CUSTOMER".equals(account.accountType()) || !"ACTIVE".equals(account.status())) {
            throw new InvalidCredentialsException();
        }
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    @Override
    public OtpRequestResult requestAdminOtp(String phone, String ip) {
        String normalized = normalizePhone(phone);
        var account = auth.findByPhone(normalized).orElseThrow(InvalidCredentialsException::new);
        if (!isAdminPortalAccount(account.accountType())) throw new InvalidCredentialsException();
        return issueOtp(normalized, "LOGIN", ip);
    }

    @Override
    public AuthResult verifyAdminOtp(String phone, String code, String platform, String deviceName, String ip, String userAgent) {
        String normalized = normalizePhone(phone);
        var challenge = validOtp(normalized, "LOGIN", code);
        var account = auth.findByPhone(normalized).orElseThrow(InvalidCredentialsException::new);
        if (!isAdminPortalAccount(account.accountType()) || !"ACTIVE".equals(account.status())) throw new InvalidCredentialsException();
        auth.consumeOtp(challenge.id());
        auth.recordLogin(account.id());
        return session(account.publicAccount(), platform, deviceName, ip, userAgent);
    }

    private OtpRequestResult issueOtp(String phone, String purpose, String ip) {
        Instant now = Instant.now();
        if (auth.countOtpRequests(phone, ip, now.minusSeconds(600)) >= 5)
            throw new ApplicationException("Đã vượt quá số lần yêu cầu mã xác thực, vui lòng thử lại sau");
        String code = "%06d".formatted(random.nextInt(1_000_000));
        String developmentCode = otpDelivery.send(phone, code);
        auth.createOtp(phone, purpose, auth.hashPassword(code), now.plusSeconds(300), ip);
        return new OtpRequestResult(300, developmentCode);
    }

    private AuthPort.OtpChallenge validOtp(String phone, String purpose, String code) {
        var challenge = auth.latestOtp(phone, purpose, Instant.now()).orElseThrow(InvalidCredentialsException::new);
        if (challenge.attempts() >= challenge.maxAttempts() || !auth.matchesPassword(code, challenge.codeHash())) {
            auth.incrementOtpAttempts(challenge.id());
            throw new InvalidCredentialsException();
        }
        return challenge;
    }

    private String normalizePhone(String phone) {
        String value = phone.strip();
        if (!PHONE.matcher(value).matches()) throw new ApplicationException("Số điện thoại không hợp lệ");
        return value;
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
