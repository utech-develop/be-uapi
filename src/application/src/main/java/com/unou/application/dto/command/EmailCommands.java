package com.unou.application.dto.command;

import java.time.Instant;
import java.util.Map;

/** Lệnh xếp email vào hàng đợi gửi (sys_notification, channel = EMAIL). */
public final class EmailCommands {
    private EmailCommands() {}

    /**
     * Email soạn sẵn nội dung.
     *
     * @param htmlBody     nội dung HTML
     * @param scheduledAt  thời điểm gửi; null = gửi ngay ở lượt quét kế tiếp
     */
    public record QueueEmail(String to, String subject, String htmlBody, EmailCategory category,
                             Long userId, Long companyId, String linkUrl, String refType, Long refId,
                             Instant scheduledAt) {
        public static QueueEmail of(String to, String subject, String htmlBody, EmailCategory category) {
            return new QueueEmail(to, subject, htmlBody, category, null, null, null, null, null, null);
        }
    }

    /**
     * Email dựng từ mẫu sys_notification_template (channel = EMAIL).
     * Biến trong mẫu viết dạng {@code {{tenBien}}}; giá trị được escape HTML khi chèn vào nội dung.
     */
    public record QueueTemplatedEmail(String to, String templateCode, Map<String, String> variables,
                                      EmailCategory category, Long userId, Long companyId, String linkUrl,
                                      String refType, Long refId, Instant scheduledAt) {
        public static QueueTemplatedEmail of(String to, String templateCode, Map<String, String> variables,
                                             EmailCategory category) {
            return new QueueTemplatedEmail(to, templateCode, variables, category, null, null, null, null, null, null);
        }
    }
}
