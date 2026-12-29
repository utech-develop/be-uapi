package com.unou.infrastructure.realtime.signalr;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
class SignalRWebSocketConfig implements WebSocketConfigurer {
    static final String NOTIFICATION_HUB_PATH = "/hubs/notifications";

    private final NotificationHubHandler notificationHub;
    private final SignalRHandshakeInterceptor handshakeInterceptor;
    private final String[] allowedOriginPatterns;

    SignalRWebSocketConfig(NotificationHubHandler notificationHub, SignalRHandshakeInterceptor handshakeInterceptor,
                           @Value("${realtime.signalr.allowed-origin-patterns:*}") String[] allowedOriginPatterns) {
        this.notificationHub = notificationHub;
        this.handshakeInterceptor = handshakeInterceptor;
        this.allowedOriginPatterns = allowedOriginPatterns;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notificationHub, NOTIFICATION_HUB_PATH)
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns(allowedOriginPatterns);
    }
}
