package com.unou.application.usecase;

import static org.junit.jupiter.api.Assertions.*;

import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.SocialAuthenticationException;
import com.unou.application.exception.SocialIdentityConflictException;
import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.SocialTokenVerifierPort;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SocialAuthTest {
    private FakeAuthPort port;
    private Map<String, SocialProfile> tokens;
    private AuthService service;

    @BeforeEach void setUp() {
        port = new FakeAuthPort();
        tokens = new HashMap<>();
        SocialTokenVerifierPort verifier = (provider, token) -> {
            var p = tokens.get(token);
            if (p == null) throw new SocialAuthenticationException("invalid");
            return p;
        };
        service = new AuthService(port, new FakeTokens(), smsOnlyOtp(), verifier);
    }

    /** Chỉ bật SMS để giữ nguyên quy tắc "phải có SĐT mới huỷ được liên kết cuối cùng". */
    private static OtpDispatcher smsOnlyOtp() {
        var channels = new java.util.EnumMap<com.unou.application.dto.command.OtpFlow, java.util.Set<com.unou.application.dto.command.OtpChannel>>(com.unou.application.dto.command.OtpFlow.class);
        for (var f : com.unou.application.dto.command.OtpFlow.values()) channels.put(f, java.util.Set.of(com.unou.application.dto.command.OtpChannel.SMS));
        return new OtpDispatcher((phone, code) -> null, null, new OtpDispatcher.Policy(channels, java.time.Duration.ofMinutes(5), false));
    }

    private static SocialProfile google(String uid, String email) {
        return new SocialProfile(SocialProvider.GOOGLE, uid, email, true, "An Nguyen", null);
    }

    @Test void newGoogleUserBecomesCustomer() {
        tokens.put("t1", google("g-1", "An@Example.com"));
        var result = service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null);
        assertEquals("CUSTOMER", result.account().accountType());
        assertNull(result.account().phone());
        assertEquals("an@example.com", port.users.get(result.account().id()).email);   // email chuẩn hoá chữ thường
        assertTrue(port.users.get(result.account().id()).emailVerified);
        assertEquals(1, port.socialIdentities(result.account().id()).size());
    }

    @Test void returningGoogleUserLogsIntoSameAccount() {
        tokens.put("t1", google("g-1", "an@example.com"));
        long first = service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null).account().id();
        long second = service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "IOS", null, null, null).account().id();
        assertEquals(first, second);
        assertEquals(1, port.users.size());
    }

    @Test void emailOfExistingAccountIsNotMergedAutomatically() {
        port.addUser("0912000001", "an@example.com", "CUSTOMER");
        tokens.put("t1", google("g-1", "an@example.com"));
        assertThrows(SocialIdentityConflictException.class,
                () -> service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null));
        assertEquals(1, port.users.size());
    }

    @Test void facebookWithoutEmailCannotCreateAccount() {
        tokens.put("fb", new SocialProfile(SocialProvider.FACEBOOK, "f-1", null, false, "Binh", null));
        assertThrows(ApplicationException.class,
                () -> service.loginCustomerWithSocial(SocialProvider.FACEBOOK, "fb", "ANDROID", null, null, null));
        assertTrue(port.users.isEmpty());
    }

    @Test void invalidTokenIsRejected() {
        assertThrows(SocialAuthenticationException.class,
                () -> service.loginCustomerWithSocial(SocialProvider.GOOGLE, "nope", "WEB", null, null, null));
    }

    @Test void adminLoginRequiresLinkedIdentity() {
        long owner = port.addUser("0912000002", "owner@example.com", "BUSINESS_OWNER");
        tokens.put("t2", google("g-2", "owner@example.com"));
        assertThrows(SocialAuthenticationException.class,
                () -> service.loginAdminWithSocial(SocialProvider.GOOGLE, "t2", "WEB", null, null, null));

        service.linkSocialIdentity(owner, SocialProvider.GOOGLE, "t2");
        var result = service.loginAdminWithSocial(SocialProvider.GOOGLE, "t2", "WEB", null, null, null);
        assertEquals(owner, result.account().id());
        assertEquals("BUSINESS_OWNER", result.account().accountType());
    }

    @Test void adminIdentityCannotLogIntoCustomerPortal() {
        long owner = port.addUser("0912000002", "owner@example.com", "BUSINESS_OWNER");
        tokens.put("t2", google("g-2", "owner@example.com"));
        service.linkSocialIdentity(owner, SocialProvider.GOOGLE, "t2");
        assertThrows(SocialAuthenticationException.class,
                () -> service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t2", "WEB", null, null, null));
    }

    @Test void customerIdentityCannotLogIntoAdminPortal() {
        tokens.put("t1", google("g-1", "an@example.com"));
        service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null);
        assertThrows(SocialAuthenticationException.class,
                () -> service.loginAdminWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null));
    }

    @Test void lockedAccountCannotLogIn() {
        tokens.put("t1", google("g-1", "an@example.com"));
        long id = service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null).account().id();
        port.users.get(id).status = "LOCKED";
        assertThrows(SocialAuthenticationException.class,
                () -> service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null));
    }

    @Test void identityLinkedToAnotherUserIsRejected() {
        long a = port.addUser("0912000003", null, "CUSTOMER");
        long b = port.addUser("0912000004", null, "CUSTOMER");
        tokens.put("t3", google("g-3", "c@example.com"));
        service.linkSocialIdentity(a, SocialProvider.GOOGLE, "t3");
        assertEquals(1, service.linkSocialIdentity(a, SocialProvider.GOOGLE, "t3").size());   // liên kết lại: idempotent
        assertThrows(SocialIdentityConflictException.class, () -> service.linkSocialIdentity(b, SocialProvider.GOOGLE, "t3"));
    }

    @Test void secondAccountOfSameProviderIsRejected() {
        long a = port.addUser("0912000003", null, "CUSTOMER");
        tokens.put("t3", google("g-3", "c@example.com"));
        tokens.put("t4", google("g-4", "d@example.com"));
        service.linkSocialIdentity(a, SocialProvider.GOOGLE, "t3");
        assertThrows(SocialIdentityConflictException.class, () -> service.linkSocialIdentity(a, SocialProvider.GOOGLE, "t4"));
    }

    @Test void cannotUnlinkTheOnlyLoginMethod() {
        tokens.put("t1", google("g-1", "an@example.com"));
        long id = service.loginCustomerWithSocial(SocialProvider.GOOGLE, "t1", "WEB", null, null, null).account().id();
        assertThrows(ApplicationException.class, () -> service.unlinkSocialIdentity(id, SocialProvider.GOOGLE));
        assertEquals(1, port.socialIdentities(id).size());
    }

    @Test void unlinkWhenPhoneRemains() {
        long id = port.addUser("0912000005", null, "CUSTOMER");
        tokens.put("t5", google("g-5", "e@example.com"));
        service.linkSocialIdentity(id, SocialProvider.GOOGLE, "t5");
        service.unlinkSocialIdentity(id, SocialProvider.GOOGLE);
        assertTrue(port.socialIdentities(id).isEmpty());
        service.unlinkSocialIdentity(id, SocialProvider.GOOGLE);   // idempotent
    }

    // --- Fakes ---

    private static final class FakeTokens implements AccessTokenPort {
        @Override public String issue(long userId, String accountType, long ttlSeconds) { return "access-" + userId; }
        @Override public TokenIdentity identity(String token) { throw new UnsupportedOperationException(); }
        @Override public String newRefreshToken() { return "refresh"; }
    }

    private static final class FakeUser {
        long id; String phone; String email; String accountType; String status = "ACTIVE"; boolean emailVerified;
        AuthPort.UserCredential credential() { return new AuthPort.UserCredential(id, phone, email, "Name", accountType, null, null, status); }
    }

    private record FakeIdentity(long userId, SocialProfile profile, Instant linkedAt) {}

    private static final class FakeAuthPort implements AuthPort {
        final Map<Long, FakeUser> users = new HashMap<>();
        final List<FakeIdentity> identities = new ArrayList<>();
        long seq = 1;

        long addUser(String phone, String email, String accountType) {
            var u = new FakeUser(); u.id = seq++; u.phone = phone; u.email = email; u.accountType = accountType;
            users.put(u.id, u);
            return u.id;
        }

        @Override public Optional<UserCredential> findById(long id) { return Optional.ofNullable(users.get(id)).map(FakeUser::credential); }
        @Override public Optional<UserCredential> findByIdentity(SocialProvider provider, String uid) {
            return identities.stream().filter(i -> i.profile().provider() == provider && i.profile().providerUid().equals(uid))
                    .findFirst().flatMap(i -> findById(i.userId()));
        }
        @Override public boolean emailInUse(String email) {
            return users.values().stream().anyMatch(u -> email.equalsIgnoreCase(u.email));
        }
        @Override public UserCredential createSocialAccount(SocialProfile p) {
            long id = addUser(null, p.email(), "CUSTOMER");
            users.get(id).emailVerified = p.emailVerified();
            linkIdentity(id, p);
            return users.get(id).credential();
        }
        @Override public void linkIdentity(long userId, SocialProfile p) { identities.add(new FakeIdentity(userId, p, Instant.now())); }
        @Override public void touchIdentity(SocialProfile p) {}
        @Override public List<LinkedIdentityResult> socialIdentities(long userId) {
            return identities.stream().filter(i -> i.userId() == userId)
                    .map(i -> new LinkedIdentityResult(i.profile().provider(), i.profile().email(), i.profile().displayName(), i.linkedAt(), null))
                    .toList();
        }
        @Override public boolean unlinkIdentity(long userId, SocialProvider provider) {
            return identities.removeIf(i -> i.userId() == userId && i.profile().provider() == provider);
        }
        @Override public void recordLogin(long userId) {}
        @Override public void createSession(long userId, String hash, String platform, String deviceName, String ip,
                                            String userAgent, Instant expiresAt) {}

        // Không dùng trong luồng mạng xã hội.
        @Override public Optional<UserCredential> findByPhone(String phone) { throw new UnsupportedOperationException(); }
        @Override public String hashPassword(String raw) { throw new UnsupportedOperationException(); }
        @Override public boolean matchesPassword(String raw, String encoded) { throw new UnsupportedOperationException(); }
        @Override public Optional<UserCredential> findByEmail(String email) { throw new UnsupportedOperationException(); }
        @Override public long countOtpRequests(com.unou.application.dto.command.OtpTarget t, String ip, Instant since) { throw new UnsupportedOperationException(); }
        @Override public void createOtp(com.unou.application.dto.command.OtpTarget t, String purpose, String codeHash, Instant expiresAt, String ip) { throw new UnsupportedOperationException(); }
        @Override public Optional<OtpChallenge> latestOtp(com.unou.application.dto.command.OtpTarget t, String purpose, Instant now) { throw new UnsupportedOperationException(); }
        @Override public UserCredential createEmailAccount(String email, String fullName) { throw new UnsupportedOperationException(); }
        @Override public void markEmailVerified(long userId) { throw new UnsupportedOperationException(); }
        @Override public void incrementOtpAttempts(long id) { throw new UnsupportedOperationException(); }
        @Override public void consumeOtp(long id) { throw new UnsupportedOperationException(); }
        @Override public UserCredential createPhoneAccount(String phone, String fullName) { throw new UnsupportedOperationException(); }
        @Override public Optional<SessionCredential> activeSession(String hash, Instant now) { throw new UnsupportedOperationException(); }
        @Override public void rotateSession(long sessionId, String hash, Instant expiresAt) { throw new UnsupportedOperationException(); }
        @Override public void revokeSession(long sessionId) { throw new UnsupportedOperationException(); }
    }
}
