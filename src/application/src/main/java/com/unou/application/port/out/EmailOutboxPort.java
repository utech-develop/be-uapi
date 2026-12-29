package com.unou.application.port.out;

import com.unou.application.dto.command.EmailCategory;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Hàng đợi email lưu trong sys_notification và mẫu trong sys_notification_template. */
public interface EmailOutboxPort {
    record OutgoingEmail(String to, String subject, String htmlBody, EmailCategory category, Long templateId,
                         Long userId, Long companyId, String linkUrl, String refType, Long refId,
                         Instant scheduledAt, boolean sendImmediately) {}

    record EmailTemplate(long id, String code, String subject, String body) {}

    /** Email đã được nhận để gửi; {@code attempts} là số lần thử tính cả lần này. */
    record QueuedEmail(long id, String to, String subject, String htmlBody, int attempts) {}

    /** Lưu email. {@code sendImmediately}: lưu ở SENDING với attempts = 1 để bộ quét không nhận trùng. */
    long enqueue(OutgoingEmail email);

    Optional<EmailTemplate> findActiveTemplate(String code);

    /**
     * Nhận tối đa {@code limit} email đến hạn (QUEUED và scheduled_at <= now, hoặc kẹt ở SENDING từ trước
     * {@code stuckBefore}), chuyển sang SENDING và tăng attempts. An toàn khi chạy nhiều instance.
     */
    List<QueuedEmail> claimDue(Instant now, Instant stuckBefore, int limit);

    void markSent(long id, String providerMessageId, Instant sentAt);

    /** Đưa lại về QUEUED để thử lại lúc {@code nextAttemptAt}. */
    void markRetry(long id, String error, Instant nextAttemptAt);

    /** Hết số lần thử: chuyển FAILED. */
    void markFailed(long id, String error);
}
