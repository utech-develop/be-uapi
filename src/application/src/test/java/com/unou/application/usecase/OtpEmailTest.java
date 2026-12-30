package com.unou.application.usecase;

import static org.junit.jupiter.api.Assertions.*;

import com.unou.application.dto.command.AuthOtpPurpose;
import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.command.EmailCommands.QueueEmail;
import com.unou.application.dto.command.EmailCommands.QueueTemplatedEmail;
import com.unou.application.dto.command.EmailTemplateCode;
import com.unou.application.dto.command.OtpChannel;
import com.unou.application.dto.command.OtpFlow;
import com.unou.application.dto.command.OtpTarget;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.dto.result.SignupCompletionResult;
import com.unou.application.exception.AccountAlreadyExistsException;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.InvalidCredentialsException;
import com.unou.application.port.in.EmailUseCase;
import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.BusinessSignupPort;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OtpEmailTest {
    private FakeAuth auth;
    private List<QueueTemplatedEmail> emails;
    private List<String> smsSent;
    private Map<OtpFlow, Set<OtpChannel>> channels;

    @BeforeEach void setUp() {
        auth = new FakeAuth();
        emails = new ArrayList<>();
        smsSent = new ArrayList<>();
        channels = new EnumMap<>(OtpFlow.class);
        channels.put(OtpFlow.CUSTOMER, Set.of(OtpChannel.SMS, OtpChannel.EMAIL));
        channels.put(OtpFlow.ADMIN, Set.of(OtpChannel.SMS, OtpChannel.EMAIL));
        channels.put(OtpFlow.BUSINESS_SIGNUP, Set.of(OtpChannel.EMAIL));
    }

    private OtpDispatcher otp() {
        return new OtpDispatcher((phone, code) -> { smsSent.add(phone); return null; }, new CapturingEmail(),
                new OtpDispatcher.Policy(channels, Duration.ofMinutes(5), true));
    }

    private AuthService authService() { return new AuthService(auth, new FakeTokens(), otp(), null); }

    @Test void customerRegistersWithEmailOtp() {
        var service = authService();
        var result = service.requestCustomerOtp(null, " An@Example.com ", AuthOtpPurpose.REGISTER, "1.1.1.1");

        assertEquals(OtpChannel.EMAIL, result.channel());
        assertEquals(300, result.expiresInSeconds());
        assertEquals(1, emails.size());
        var mail = emails.get(0);
        assertEquals("an@example.com", mail.to());
        assertEquals(EmailTemplateCode.OTP_REGISTER, mail.templateCode());
        assertEquals(result.developmentCode(), mail.variables().get("code"));
        assertEquals("5", mail.variables().get("minutes"));

        var session = service.verifyCustomerOtp(null, "an@example.com", result.developmentCode(),
                AuthOtpPurpose.REGISTER, "An", "WEB", null, null, null);
        assertEquals("an@example.com", session.account().email());
        assertNull(session.account().phone());
        assertEquals("CUSTOMER", session.account().accountType());
    }

    @Test void customerLoginForUnknownEmailSendsNothing() {
        var result = authService().requestCustomerOtp(null, "ghost@example.com", AuthOtpPurpose.LOGIN, null);
        assertEquals(OtpChannel.EMAIL, result.channel());
        assertNull(result.developmentCode());
        assertTrue(emails.isEmpty());
    }

    @Test void registeringAnEmailThatIsTakenFails() {
        auth.add(null, "an@example.com", "CUSTOMER");
        assertThrows(AccountAlreadyExistsException.class,
                () -> authService().requestCustomerOtp(null, "an@example.com", AuthOtpPurpose.REGISTER, null));
    }

    @Test void phoneAndEmailTogetherOrNeitherAreRejected() {
        var service = authService();
        assertThrows(ApplicationException.class,
                () -> service.requestCustomerOtp("0912345678", "an@example.com", AuthOtpPurpose.LOGIN, null));
        assertThrows(ApplicationException.class,
                () -> service.requestCustomerOtp(" ", null, AuthOtpPurpose.LOGIN, null));
    }

    @Test void disabledChannelIsRejected() {
        channels.put(OtpFlow.ADMIN, Set.of(OtpChannel.SMS));
        auth.add(null, "boss@example.com", "BUSINESS_OWNER");
        var ex = assertThrows(ApplicationException.class,
                () -> authService().requestAdminOtp(null, "boss@example.com", null));
        assertEquals("Chưa hỗ trợ nhận mã xác thực qua email", ex.getMessage());
        assertTrue(emails.isEmpty());
    }

    @Test void adminLogsInWithEmailOtpAndEmailBecomesVerified() {
        long id = auth.add(null, "boss@example.com", "BUSINESS_OWNER");
        var service = authService();
        var result = service.requestAdminOtp(null, "BOSS@example.com", null);
        assertEquals(EmailTemplateCode.OTP_LOGIN, emails.get(0).templateCode());

        assertThrows(InvalidCredentialsException.class,
                () -> service.verifyAdminOtp(null, "boss@example.com", "000000".equals(result.developmentCode()) ? "111111" : "000000",
                        "WEB", null, null, null));
        var session = service.verifyAdminOtp(null, "boss@example.com", result.developmentCode(), "WEB", null, null, null);
        assertEquals(id, session.account().id());
        assertTrue(auth.users.get(id).emailVerified);
    }

    @Test void phoneOtpStillGoesBySms() {
        auth.add("0912345678", null, "CUSTOMER");
        var result = authService().requestCustomerOtp("0912345678", null, AuthOtpPurpose.LOGIN, null);
        assertEquals(OtpChannel.SMS, result.channel());
        assertEquals(List.of("0912345678"), smsSent);
        assertTrue(emails.isEmpty());
    }

    @Test void businessSignupSendsCodeToConfiguredChannels() {
        channels.put(OtpFlow.BUSINESS_SIGNUP, Set.of(OtpChannel.EMAIL, OtpChannel.SMS));
        BusinessSignupPort signups = new BusinessSignupPort() {
            @Override public long createPending(BusinessSignupCommand c, String phone, String hash, Instant now, Instant exp) { return 42; }
            @Override public SignupCompletionResult confirm(long id, String code, Instant now) { throw new UnsupportedOperationException(); }
        };
        var service = new BusinessSignupService(signups, auth, otp());
        var result = service.register(new BusinessSignupCommand("INDIVIDUAL", "Bình", "0912 345 678", "Binh@Example.com",
                null, null, null, true, null, null));

        assertEquals(42, result.signupId());
        assertEquals(List.of(OtpChannel.SMS, OtpChannel.EMAIL), result.otpChannels());
        assertEquals(List.of("0912345678"), smsSent);
        var mail = emails.get(0);
        assertEquals("binh@example.com", mail.to());
        assertEquals(EmailTemplateCode.OTP_BUSINESS_SIGNUP, mail.templateCode());
        assertEquals("Bình", mail.variables().get("fullName"));
        assertEquals(result.developmentCode(), mail.variables().get("code"));
    }

    @Test void businessSignupWithoutChannelsFails() {
        channels.put(OtpFlow.BUSINESS_SIGNUP, Set.of());
        var service = new BusinessSignupService(null, auth, otp());
        assertThrows(ApplicationException.class, () -> service.register(new BusinessSignupCommand("INDIVIDUAL", "Bình",
                "0912345678", "binh@example.com", null, null, null, true, null, null)));
    }

    // --- fakes ---

    private final class CapturingEmail implements EmailUseCase {
        @Override public long queue(QueueEmail c) { throw new UnsupportedOperationException(); }
        @Override public long queueTemplate(QueueTemplatedEmail c) { throw new UnsupportedOperationException(); }
        @Override public long sendNow(QueueEmail c) { throw new UnsupportedOperationException(); }
        @Override public long sendTemplateNow(QueueTemplatedEmail c) { emails.add(c); return emails.size(); }
        @Override public int dispatchDue(int limit) { return 0; }
    }

    private static final class FakeTokens implements AccessTokenPort {
        @Override public String issue(long userId, String accountType, long ttlSeconds) { return "access-" + userId; }
        @Override public TokenIdentity identity(String token) { throw new UnsupportedOperationException(); }
        @Override public String newRefreshToken() { return "refresh"; }
    }

    private static final class User {
        long id; String phone; String email; String accountType; boolean emailVerified;
        AuthPort.UserCredential credential() { return new AuthPort.UserCredential(id, phone, email, "Name", accountType, null, null, "ACTIVE"); }
    }

    private record Otp(long id, OtpTarget target, String purpose, String code, Instant expiresAt) {}

    /** Hash = plain code (good enough for a fake). */
    private static final class FakeAuth implements AuthPort {
        final Map<Long, User> users = new HashMap<>();
        final List<Otp> otps = new ArrayList<>();
        long seq = 1;

        long add(String phone, String email, String type) {
            var u = new User(); u.id = seq++; u.phone = phone; u.email = email; u.accountType = type;
            users.put(u.id, u); return u.id;
        }

        @Override public Optional<UserCredential> findByPhone(String phone) {
            return users.values().stream().filter(u -> phone.equals(u.phone)).findFirst().map(User::credential);
        }
        @Override public Optional<UserCredential> findById(long id) { return Optional.ofNullable(users.get(id)).map(User::credential); }
        @Override public Optional<UserCredential> findByEmail(String email) {
            return users.values().stream().filter(u -> email.equalsIgnoreCase(u.email)).findFirst().map(User::credential);
        }
        @Override public String hashPassword(String raw) { return raw; }
        @Override public boolean matchesPassword(String raw, String encoded) { return raw.equals(encoded); }
        @Override public void recordLogin(long userId) {}
        @Override public long countOtpRequests(OtpTarget target, String ip, Instant since) {
            return otps.stream().filter(o -> o.target.equals(target)).count();
        }
        @Override public void createOtp(OtpTarget target, String purpose, String codeHash, Instant expiresAt, String ip) {
            otps.add(new Otp(otps.size() + 1, target, purpose, codeHash, expiresAt));
        }
        @Override public Optional<OtpChallenge> latestOtp(OtpTarget target, String purpose, Instant now) {
            return otps.stream().filter(o -> o.target.equals(target) && o.purpose.equals(purpose) && o.expiresAt.isAfter(now))
                    .reduce((a, b) -> b).map(o -> new OtpChallenge(o.id, o.code, (short) 0, (short) 5, o.expiresAt));
        }
        @Override public void incrementOtpAttempts(long id) {}
        @Override public void consumeOtp(long id) {}
        @Override public UserCredential createPhoneAccount(String phone, String fullName) {
            return users.get(add(phone, null, "CUSTOMER")).credential();
        }
        @Override public UserCredential createEmailAccount(String email, String fullName) {
            var u = users.get(add(null, email, "CUSTOMER")); u.emailVerified = true; return u.credential();
        }
        @Override public void markEmailVerified(long userId) { users.get(userId).emailVerified = true; }
        @Override public void createSession(long userId, String hash, String platform, String deviceName, String ip,
                                            String userAgent, Instant expiresAt) {}
        @Override public Optional<SessionCredential> activeSession(String hash, Instant now) { throw new UnsupportedOperationException(); }
        @Override public void rotateSession(long sessionId, String hash, Instant expiresAt) { throw new UnsupportedOperationException(); }
        @Override public void revokeSession(long sessionId) { throw new UnsupportedOperationException(); }
        @Override public Optional<UserCredential> findByIdentity(SocialProvider provider, String uid) { throw new UnsupportedOperationException(); }
        @Override public boolean emailInUse(String email) { throw new UnsupportedOperationException(); }
        @Override public UserCredential createSocialAccount(SocialProfile p) { throw new UnsupportedOperationException(); }
        @Override public void linkIdentity(long userId, SocialProfile p) { throw new UnsupportedOperationException(); }
        @Override public void touchIdentity(SocialProfile p) { throw new UnsupportedOperationException(); }
        @Override public List<LinkedIdentityResult> socialIdentities(long userId) { throw new UnsupportedOperationException(); }
        @Override public boolean unlinkIdentity(long userId, SocialProvider provider) { throw new UnsupportedOperationException(); }
    }
}
