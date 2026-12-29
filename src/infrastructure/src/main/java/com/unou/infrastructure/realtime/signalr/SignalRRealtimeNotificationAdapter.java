package com.unou.infrastructure.realtime.signalr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unou.application.port.out.RealtimeNotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Gửi Invocation SignalR tới mọi kết nối của tài khoản. Trong giao dịch thì chờ commit mới gửi,
 * để client không nhận thông báo của giao dịch bị rollback. Lỗi gửi chỉ ghi log, không làm hỏng nghiệp vụ.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class SignalRRealtimeNotificationAdapter implements RealtimeNotificationPort {
    private final ObjectMapper json;
    private final SignalRBackplane backplane;

    @Override
    public void sendToUser(long userId, String method, Object payload) {
        String frame = SignalRProtocol.invocation(json, method, payload);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish(userId, method, frame);
                }
            });
        } else {
            publish(userId, method, frame);
        }
    }

    private void publish(long userId, String method, String frame) {
        try {
            backplane.publish(userId, frame);
        } catch (RuntimeException e) {
            log.warn("Không đẩy được sự kiện SignalR {} tới tài khoản {}: {}", method, userId, e.getMessage());
        }
    }
}
