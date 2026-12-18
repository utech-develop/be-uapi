package com.unou.bootstrap.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unou.application.port.out.AccessTokenPort;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.security.SecureRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenService implements AccessTokenPort {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final ObjectMapper mapper;
    private final byte[] secret;
    private final SecureRandom random = new SecureRandom();

    public JwtTokenService(ObjectMapper mapper, @Value("${auth.jwt-secret}") String secret) {
        this.mapper = mapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) throw new IllegalArgumentException("auth.jwt-secret must be at least 32 bytes");
    }

    @Override
    public String issue(long userId, String accountType, long ttlSeconds) {
        try {
            String header = ENCODER.encodeToString(mapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = ENCODER.encodeToString(mapper.writeValueAsBytes(Map.of(
                    "sub", Long.toString(userId), "accountType", accountType, "iat", Instant.now().getEpochSecond(),
                    "exp", Instant.now().plusSeconds(ttlSeconds).getEpochSecond())));
            String content = header + "." + payload;
            return content + "." + ENCODER.encodeToString(sign(content));
        } catch (Exception e) { throw new IllegalStateException("Could not issue access token", e); }
    }

    @Override
    public TokenIdentity identity(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) throw new IllegalArgumentException();
            String content = parts[0] + "." + parts[1];
            if (!java.security.MessageDigest.isEqual(sign(content), DECODER.decode(parts[2]))) throw new IllegalArgumentException();
            var header = mapper.readTree(DECODER.decode(parts[0]));
            var payload = mapper.readTree(DECODER.decode(parts[1]));
            if (!"HS256".equals(header.path("alg").asText()) || payload.path("exp").asLong() <= Instant.now().getEpochSecond()) throw new IllegalArgumentException();
            String accountType = payload.path("accountType").asText();
            if (accountType.isBlank()) throw new IllegalArgumentException();
            return new TokenIdentity(Long.parseLong(payload.path("sub").asText()), accountType);
        } catch (Exception e) { throw new IllegalArgumentException("Invalid access token", e); }
    }

    @Override
    public String newRefreshToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return ENCODER.encodeToString(bytes);
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.US_ASCII));
    }
}
