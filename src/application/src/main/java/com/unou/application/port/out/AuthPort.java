package com.unou.application.port.out;

import com.unou.application.dto.command.OtpTarget;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.AuthResult.Account;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

public interface AuthPort {
    Optional<UserCredential> findByPhone(String phone);
    Optional<UserCredential> findById(long id);
    /** Tìm theo email (không phân biệt hoa thường). */
    Optional<UserCredential> findByEmail(String email);
    String hashPassword(String rawPassword);
    boolean matchesPassword(String rawPassword, String encodedPassword);
    void recordLogin(long userId);
    long countOtpRequests(OtpTarget target, String ip, Instant since);
    void createOtp(OtpTarget target, String purpose, String codeHash, Instant expiresAt, String ip);
    Optional<OtpChallenge> latestOtp(OtpTarget target, String purpose, Instant now);
    void incrementOtpAttempts(long id);
    void consumeOtp(long id);
    UserCredential createPhoneAccount(String phone, String fullName);
    /** Tạo CUSTOMER bằng email đã xác minh qua OTP. */
    UserCredential createEmailAccount(String email, String fullName);
    void markEmailVerified(long userId);
    void createSession(long userId, String refreshTokenHash, String platform, String deviceName, String ip,
                       String userAgent, Instant expiresAt);
    Optional<SessionCredential> activeSession(String refreshTokenHash, Instant now);
    void rotateSession(long sessionId, String refreshTokenHash, Instant expiresAt);
    void revokeSession(long sessionId);

    // --- Đăng nhập mạng xã hội ---
    Optional<UserCredential> findByIdentity(SocialProvider provider, String providerUid);
    boolean emailInUse(String email);
    /** Tạo user CUSTOMER + identity + role trong một transaction. */
    UserCredential createSocialAccount(SocialProfile profile);
    void linkIdentity(long userId, SocialProfile profile);
    /** Cập nhật last_used_at, tên và ảnh mới nhất từ nhà cung cấp. */
    void touchIdentity(SocialProfile profile);
    List<LinkedIdentityResult> socialIdentities(long userId);
    /** @return true nếu có identity bị xoá */
    boolean unlinkIdentity(long userId, SocialProvider provider);

    record OtpChallenge(long id, String codeHash, short attempts, short maxAttempts, Instant expiresAt) {}
    record SessionCredential(long id, long userId, String accountType) {}
    record UserCredential(long id, String phone, String email, String fullName, String accountType, Long companyId, String passwordHash, String status) {
        public Account publicAccount() { return new Account(id, phone, email, fullName, accountType, companyId); }
    }
}
