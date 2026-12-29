package com.unou.infrastructure.realtime.signalr;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Chỉ gửi tới kết nối trên instance hiện tại. Đủ khi chạy 1 instance. */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "realtime.signalr", name = "backplane", havingValue = "local", matchIfMissing = true)
class LocalSignalRBackplane implements SignalRBackplane {
    private final SignalRConnectionRegistry registry;

    @Override
    public void publish(long userId, String frame) {
        registry.sendToUser(userId, frame);
    }
}
