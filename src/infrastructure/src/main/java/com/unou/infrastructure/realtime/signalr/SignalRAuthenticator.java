package com.unou.infrastructure.realtime.signalr;

import com.unou.application.port.out.AccessTokenPort;
import com.unou.application.port.out.AuthPort;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Xác thực kết nối SignalR bằng access token của hệ thống.
 * Trình duyệt không gắn được header khi mở WebSocket nên {@code @microsoft/signalr} gửi token qua query
 * {@code access_token}; request negotiate thì gửi qua header {@code Authorization: Bearer}. Nhận cả hai.
 */
@Component
@RequiredArgsConstructor
class SignalRAuthenticator {
    private final AccessTokenPort tokens;
    private final AuthPort auth;

    Optional<Long> authenticate(String authorizationHeader, String accessTokenQuery) {
        String token = null;
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) token = authorizationHeader.substring(7);
        else if (accessTokenQuery != null && !accessTokenQuery.isBlank()) token = accessTokenQuery;
        if (token == null) return Optional.empty();
        try {
            var identity = tokens.identity(token);
            return auth.findById(identity.userId())
                    .filter(user -> "ACTIVE".equals(user.status()) && identity.accountType().equals(user.accountType()))
                    .map(user -> identity.userId());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
