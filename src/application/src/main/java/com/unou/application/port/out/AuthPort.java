package com.unou.application.port.out;

import com.unou.application.dto.result.AuthResult.Account;
import java.util.Optional;
import java.time.Instant;

public interface AuthPort {
    Optional<UserCredential> findByPhone(String phone);
    Optional<UserCredential> findById(long id);
    String hashPassword(String rawPassword);
    boolean matchesPassword(String rawPassword, String encodedPassword);
    void recordLogin(long userId);
    long countOtpRequests(String phone, String ip, Instant since);
    void createOtp(String phone, String purpose, String codeHash, Instant expiresAt, String ip);
    Optional<OtpChallenge> latestOtp(String phone, String purpose, Instant now);
    void incrementOtpAttempts(long id);
    void consumeOtp(long id);
    UserCredential createPhoneAccount(String phone, String fullName);
    void createSession(long userId, String refreshTokenHash, String platform, String deviceName, String ip,
                       String userAgent, Instant expiresAt);
    Optional<SessionCredential> activeSession(String refreshTokenHash, Instant now);
    void rotateSession(long sessionId, String refreshTokenHash, Instant expiresAt);
    void revokeSession(long sessionId);

    record OtpChallenge(long id, String codeHash, short attempts, short maxAttempts, Instant expiresAt) {}
    record SessionCredential(long id, long userId, String accountType) {}
    record UserCredential(long id, String phone, String fullName, String accountType, String passwordHash, String status) {
        public Account publicAccount() { return new Account(id, phone, fullName, accountType); }
    }
}
