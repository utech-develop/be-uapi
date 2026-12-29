package com.unou.infrastructure.realtime.signalr;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint negotiate của SignalR. Client {@code @microsoft/signalr} gọi trước khi mở WebSocket.
 * Chỉ quảng bá transport WebSockets, nên client phải để transport mặc định hoặc chọn WebSockets.
 */
@RestController
@RequiredArgsConstructor
class SignalRNegotiateController {
    private final SignalRAuthenticator authenticator;

    @PostMapping(SignalRWebSocketConfig.NOTIFICATION_HUB_PATH + "/negotiate")
    ResponseEntity<Map<String, Object>> negotiate(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam(value = "access_token", required = false) String accessToken,
            @RequestParam(value = "negotiateVersion", defaultValue = "0") int negotiateVersion) {
        if (authenticator.authenticate(authorization, accessToken).isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String connectionId = UUID.randomUUID().toString();
        var transports = List.of(Map.of("transport", "WebSockets", "transferFormats", List.of("Text")));
        if (negotiateVersion >= 1) {
            return ResponseEntity.ok(Map.of(
                    "negotiateVersion", 1,
                    "connectionId", connectionId,
                    "connectionToken", UUID.randomUUID().toString(),
                    "availableTransports", transports));
        }
        return ResponseEntity.ok(Map.of("connectionId", connectionId, "availableTransports", transports));
    }
}
