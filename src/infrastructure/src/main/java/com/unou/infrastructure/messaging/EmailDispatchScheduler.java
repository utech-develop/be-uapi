package com.unou.infrastructure.messaging;

import com.unou.application.port.in.EmailUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Quét hàng đợi sys_notification định kỳ và gửi email đến hạn. Tắt bằng {@code email.dispatch.enabled=false}. */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "email.dispatch", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EmailDispatchScheduler {
    private final EmailUseCase emails;
    private final Environment environment;

    @Scheduled(initialDelayString = "${email.dispatch.initial-delay-ms:30000}",
               fixedDelayString = "${email.dispatch.fixed-delay-ms:15000}")
    public void dispatch() {
        int batchSize = environment.getProperty("email.dispatch.batch-size", Integer.class, 50);
        try {
            int sent = emails.dispatchDue(batchSize);
            if (sent > 0) log.info("Đã gửi {} email", sent);
        } catch (RuntimeException e) {
            log.warn("Lượt quét gửi email lỗi: {}", e.getMessage(), e);
        }
    }
}
