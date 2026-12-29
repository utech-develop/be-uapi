package com.unou.infrastructure.realtime.signalr;

import java.io.IOException;
import java.time.Instant;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

/** Một kết nối SignalR đang mở. Gửi tin an toàn khi nhiều luồng cùng gửi. */
final class SignalRConnection {
    private static final int SEND_TIME_LIMIT_MS = 10_000;
    private static final int BUFFER_SIZE_LIMIT = 512 * 1024;

    private final WebSocketSession session;
    private final long userId;
    private final StringBuilder inbound = new StringBuilder();
    private volatile boolean handshakeCompleted;
    private volatile Instant lastReceivedAt = Instant.now();

    SignalRConnection(WebSocketSession session, long userId) {
        this.session = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT);
        this.userId = userId;
    }

    String id() { return session.getId(); }
    long userId() { return userId; }
    StringBuilder inbound() { return inbound; }
    boolean handshakeCompleted() { return handshakeCompleted; }
    void completeHandshake() { handshakeCompleted = true; }
    Instant lastReceivedAt() { return lastReceivedAt; }
    void touch() { lastReceivedAt = Instant.now(); }
    boolean isOpen() { return session.isOpen(); }

    void send(String frame) throws IOException {
        session.sendMessage(new TextMessage(frame));
    }

    void closeQuietly() {
        try {
            session.close();
        } catch (IOException ignored) {
            // kết nối đã hỏng, không cần xử lý thêm
        }
    }
}
