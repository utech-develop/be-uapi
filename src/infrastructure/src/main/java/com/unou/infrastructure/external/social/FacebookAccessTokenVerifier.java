package com.unou.infrastructure.external.social;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.SocialAuthenticationException;
import com.unou.application.port.out.SocialTokenVerifierPort.SocialProfile;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Xác minh Facebook user access token do client lấy qua Facebook Login SDK.
 * <ol>
 *   <li>{@code debug_token} bằng app access token: token còn hiệu lực và được cấp cho đúng app Unou
 *       (chặn token của app khác bị đem sang dùng).</li>
 *   <li>{@code /me} kèm {@code appsecret_proof} để lấy id, tên, email, ảnh.</li>
 * </ol>
 */
@Slf4j
@Component
public class FacebookAccessTokenVerifier {
    private static final String GRAPH = "https://graph.facebook.com/";

    private final String appId;
    private final String appSecret;
    private final String graphVersion;
    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public FacebookAccessTokenVerifier(@Value("${auth.facebook.app-id:}") String appId,
                                       @Value("${auth.facebook.app-secret:}") String appSecret,
                                       @Value("${auth.facebook.graph-version:v23.0}") String graphVersion,
                                       ObjectMapper mapper) {
        this.appId = appId.strip();
        this.appSecret = appSecret.strip();
        this.graphVersion = graphVersion.strip();
        this.mapper = mapper;
    }

    public SocialProfile verify(String accessToken) {
        if (appId.isEmpty() || appSecret.isEmpty()) throw new ApplicationException("Chưa cấu hình đăng nhập Facebook");

        JsonNode debug = get("debug_token?input_token=" + enc(accessToken) + "&access_token=" + enc(appId + "|" + appSecret))
                .path("data");
        String userId = text(debug, "user_id");
        if (!debug.path("is_valid").asBoolean(false) || !appId.equals(text(debug, "app_id")) || userId == null)
            throw invalid();

        JsonNode me = get("me?fields=id,name,email,picture.width(256).height(256)&access_token=" + enc(accessToken)
                + "&appsecret_proof=" + appSecretProof(accessToken));
        if (!userId.equals(text(me, "id"))) throw invalid();

        // Facebook không cho biết email đã xác minh hay chưa: không đánh dấu email_verified.
        return new SocialProfile(SocialProvider.FACEBOOK, userId, text(me, "email"), false,
                text(me, "name"), text(me.path("picture").path("data"), "url"));
    }

    private JsonNode get(String pathAndQuery) {
        var request = HttpRequest.newBuilder(URI.create(GRAPH + graphVersion + "/" + pathAndQuery))
                .timeout(Duration.ofSeconds(10)).GET().build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) return mapper.readTree(response.body());
            // Graph API trả 400/401/403 (OAuthException) khi token sai, hết hạn hoặc bị thu hồi.
            if (response.statusCode() >= 400 && response.statusCode() < 500) throw invalid();
            log.warn("Facebook Graph API returned HTTP {}", response.statusCode());
            throw new ApplicationException("Không xác minh được với Facebook, vui lòng thử lại");
        } catch (IOException e) {
            log.warn("Could not reach Facebook Graph API: {}", e.getMessage());
            throw new ApplicationException("Không kết nối được Facebook, vui lòng thử lại");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApplicationException("Không kết nối được Facebook, vui lòng thử lại");
        }
    }

    /** HMAC-SHA256(access_token, app_secret): Facebook dùng để chứng minh request đến từ server của app. */
    private String appSecretProof(String accessToken) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(accessToken.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static SocialAuthenticationException invalid() {
        return new SocialAuthenticationException("Phiên đăng nhập Facebook không hợp lệ hoặc đã hết hạn");
    }

    private static String enc(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isValueNode() && !value.asText().isBlank() ? value.asText() : null;
    }
}
