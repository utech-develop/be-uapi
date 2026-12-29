package com.unou.infrastructure.external.social;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.SocialAuthenticationException;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.net.MalformedURLException;
import java.net.URI;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Xác minh Google ID token do client lấy qua Google Identity Services (web) hoặc Google Sign-In (Android/iOS).
 * Kiểm tra chữ ký RS256 bằng khoá công khai của Google (có cache), {@code iss}, {@code exp}
 * và {@code aud} phải là một trong các client ID của Unou.
 */
@Slf4j
@Component
public class GoogleIdTokenVerifier {
    private static final String JWKS_URL = "https://www.googleapis.com/oauth2/v3/certs";
    private static final Set<String> ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private final Set<String> clientIds;
    private final ConfigurableJWTProcessor<SecurityContext> processor;

    public GoogleIdTokenVerifier(@Value("${auth.google.client-ids:}") String clientIds) throws MalformedURLException {
        this.clientIds = Arrays.stream(clientIds.split(","))
                .map(String::strip).filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());
        JWKSource<SecurityContext> keys = JWKSourceBuilder.<SecurityContext>create(URI.create(JWKS_URL).toURL())
                .retrying(true).build();
        var jwtProcessor = new DefaultJWTProcessor<SecurityContext>();
        jwtProcessor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keys));
        jwtProcessor.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>(
                this.clientIds.isEmpty() ? null : this.clientIds, null, Set.of("sub", "iss", "aud", "exp", "iat"), null));
        this.processor = jwtProcessor;
    }

    public SocialProfile verify(String idToken) {
        if (clientIds.isEmpty()) throw new ApplicationException("Chưa cấu hình đăng nhập Google");
        JWTClaimsSet claims;
        try {
            claims = processor.process(idToken, null);
        } catch (ParseException | BadJOSEException e) {
            throw new SocialAuthenticationException("Phiên đăng nhập Google không hợp lệ hoặc đã hết hạn");
        } catch (JOSEException e) {
            log.warn("Could not verify Google ID token: {}", e.getMessage());
            throw new ApplicationException("Không xác minh được với Google, vui lòng thử lại");
        }
        if (!ISSUERS.contains(claims.getIssuer()))
            throw new SocialAuthenticationException("Phiên đăng nhập Google không hợp lệ hoặc đã hết hạn");
        Object verified = claims.getClaim("email_verified");
        return new SocialProfile(SocialProvider.GOOGLE, claims.getSubject(), stringClaim(claims, "email"),
                Boolean.TRUE.equals(verified) || "true".equals(verified),
                stringClaim(claims, "name"), stringClaim(claims, "picture"));
    }

    private static String stringClaim(JWTClaimsSet claims, String name) {
        Object value = claims.getClaim(name);
        return value instanceof String s && !s.isBlank() ? s : null;
    }
}
