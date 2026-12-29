package com.unou.infrastructure.realtime.signalr;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Các kết nối SignalR đã handshake xong trên instance này, nhóm theo tài khoản. */
@Slf4j
@Component
class SignalRConnectionRegistry {
    private final Map<Long, Set<SignalRConnection>> byUser = new ConcurrentHashMap<>();

    void add(SignalRConnection connection) {
        byUser.computeIfAbsent(connection.userId(), id -> ConcurrentHashMap.newKeySet()).add(connection);
    }

    void remove(SignalRConnection connection) {
        byUser.computeIfPresent(connection.userId(), (id, set) -> {
            set.remove(connection);
            return set.isEmpty() ? null : set;
        });
    }

    /** Gửi tới mọi kết nối của tài khoản trên instance này; kết nối hỏng bị đóng và gỡ khỏi danh sách. */
    void sendToUser(long userId, String frame) {
        Set<SignalRConnection> connections = byUser.get(userId);
        if (connections == null) return;
        for (SignalRConnection connection : connections) send(connection, frame);
    }

    void send(SignalRConnection connection, String frame) {
        try {
            connection.send(frame);
        } catch (IOException | RuntimeException e) {
            log.debug("Gửi SignalR tới kết nối {} lỗi, đóng kết nối: {}", connection.id(), e.getMessage());
            remove(connection);
            connection.closeQuietly();
        }
    }
}
