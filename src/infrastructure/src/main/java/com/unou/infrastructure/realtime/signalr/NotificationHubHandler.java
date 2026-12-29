package com.unou.infrastructure.realtime.signalr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Hub {@code /hubs/notifications}: nhận handshake, Ping, Close từ client và giữ kết nối sống.
 * Server gửi Ping theo {@code realtime.signalr.keep-alive-interval-ms} (mặc định 15000, khớp serverTimeout 30s
 * của client) và đóng kết nối im lặng quá {@code realtime.signalr.client-timeout} (mặc định 30s).
 */
@Slf4j
@Component
class NotificationHubHandler extends TextWebSocketHandler {
    static final String USER_ID_ATTRIBUTE = "signalr.userId";
    private static final int MAX_BUFFERED_CHARS = 64 * 1024;

    private final SignalRConnectionRegistry registry;
    private final ObjectMapper json;
    private final Duration clientTimeout;
    private final Map<String, SignalRConnection> connections = new ConcurrentHashMap<>();

    NotificationHubHandler(SignalRConnectionRegistry registry, ObjectMapper json,
                           @Value("${realtime.signalr.client-timeout:30s}") Duration clientTimeout) {
        this.registry = registry;
        this.json = json;
        this.clientTimeout = clientTimeout;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = (Long) session.getAttributes().get(USER_ID_ATTRIBUTE);
        if (userId == null) {
            closeSession(session, CloseStatus.POLICY_VIOLATION);
            return;
        }
        connections.put(session.getId(), new SignalRConnection(session, userId));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        SignalRConnection connection = connections.get(session.getId());
        if (connection == null) return;
        connection.touch();
        StringBuilder buffer = connection.inbound();
        synchronized (buffer) {
            buffer.append(message.getPayload());
            if (buffer.length() > MAX_BUFFERED_CHARS) {
                closeWithError(connection, "Tin nhắn quá lớn");
                return;
            }
            for (String record : SignalRProtocol.drainRecords(buffer)) {
                if (!connection.isOpen()) return;
                handleRecord(connection, record);
            }
        }
    }

    private void handleRecord(SignalRConnection connection, String record) {
        JsonNode node;
        try {
            node = json.readTree(record);
        } catch (IOException e) {
            closeWithError(connection, "Tin nhắn không phải JSON hợp lệ");
            return;
        }
        if (!connection.handshakeCompleted()) {
            handshake(connection, node);
            return;
        }
        switch (SignalRProtocol.type(node)) {
            case SignalRProtocol.PING, SignalRProtocol.CANCEL_INVOCATION -> { /* đã touch() */ }
            case SignalRProtocol.CLOSE -> {
                registry.remove(connection);
                connection.closeQuietly();
            }
            case SignalRProtocol.INVOCATION, SignalRProtocol.STREAM_INVOCATION -> {
                String invocationId = node.path("invocationId").asText(null);
                if (invocationId != null) {
                    String target = node.path("target").asText("");
                    registry.send(connection, SignalRProtocol.completionError(json, invocationId,
                            "Method '" + target + "' does not exist on hub 'notifications'. Use the REST API instead."));
                }
            }
            default -> log.debug("Bỏ qua tin SignalR loại {} từ kết nối {}", SignalRProtocol.type(node), connection.id());
        }
    }

    private void handshake(SignalRConnection connection, JsonNode node) {
        String protocol = node.path("protocol").asText("");
        int version = node.path("version").asInt(-1);
        if (!"json".equals(protocol) || version != 1) {
            try {
                connection.send(SignalRProtocol.handshakeError(json,
                        "Requested protocol '" + protocol + "' version " + version + " is not supported. Use 'json' version 1."));
            } catch (IOException ignored) {
                // vẫn đóng kết nối bên dưới
            }
            connections.remove(connection.id());
            connection.closeQuietly();
            return;
        }
        connection.completeHandshake();
        registry.add(connection);
        registry.send(connection, SignalRProtocol.HANDSHAKE_OK);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        SignalRConnection connection = connections.remove(session.getId());
        if (connection != null) registry.remove(connection);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.debug("Lỗi transport SignalR ở kết nối {}: {}", session.getId(), exception.getMessage());
    }

    /** Giữ kết nối sống và dọn kết nối im lặng quá lâu (kể cả kết nối chưa handshake). */
    @Scheduled(fixedDelayString = "${realtime.signalr.keep-alive-interval-ms:15000}",
               initialDelayString = "${realtime.signalr.keep-alive-interval-ms:15000}")
    public void keepAlive() {
        Instant deadline = Instant.now().minus(clientTimeout);
        for (SignalRConnection connection : connections.values()) {
            if (!connection.isOpen()) {
                connections.remove(connection.id());
                registry.remove(connection);
            } else if (connection.lastReceivedAt().isBefore(deadline)) {
                closeWithError(connection, "Server timeout elapsed without receiving a message from the client.");
            } else if (connection.handshakeCompleted()) {
                registry.send(connection, SignalRProtocol.PING_FRAME);
            }
        }
    }

    private void closeWithError(SignalRConnection connection, String error) {
        try {
            connection.send(SignalRProtocol.close(json, error, false));
        } catch (IOException ignored) {
            // vẫn đóng kết nối bên dưới
        }
        connections.remove(connection.id());
        registry.remove(connection);
        connection.closeQuietly();
    }

    private static void closeSession(WebSocketSession session, CloseStatus status) {
        try {
            session.close(status);
        } catch (IOException ignored) {
            // không còn gì để làm
        }
    }
}
