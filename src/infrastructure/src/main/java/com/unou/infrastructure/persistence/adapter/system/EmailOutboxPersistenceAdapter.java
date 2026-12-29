package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.port.out.EmailOutboxPort;
import com.unou.infrastructure.persistence.entity.system.NotificationJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationCategory;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationStatus;
import com.unou.infrastructure.persistence.repository.system.NotificationTemplateJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemNotificationJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class EmailOutboxPersistenceAdapter implements EmailOutboxPort {
    private final SystemNotificationJpaRepository notifications;
    private final NotificationTemplateJpaRepository templates;

    @Override
    @Transactional
    public long enqueue(OutgoingEmail email) {
        var n = new NotificationJpaEntity();
        n.setChannel(NotificationChannel.EMAIL);
        n.setCategory(NotificationCategory.valueOf(email.category().name()));
        n.setEmail(email.to());
        n.setUserId(email.userId());
        n.setCompanyId(email.companyId());
        n.setTemplateId(email.templateId());
        n.setTitle(email.subject());
        n.setBody(email.htmlBody());
        n.setLinkUrl(email.linkUrl());
        n.setRefType(email.refType());
        n.setRefId(email.refId());
        if (email.sendImmediately()) {
            n.setStatus(NotificationStatus.SENDING);   // bộ quét không nhận trùng khi đang gửi ngay
            n.setAttempts((short) 1);
        } else {
            n.setStatus(NotificationStatus.QUEUED);
        }
        n.setScheduledAt(email.scheduledAt());
        return notifications.save(n).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmailTemplate> findActiveTemplate(String code) {
        return templates.findByCodeAndChannelAndActiveTrue(code, NotificationChannel.EMAIL)
                .map(t -> new EmailTemplate(t.getId(), t.getCode(), t.getTitle(), t.getBody()));
    }

    @Override
    @Transactional
    public List<QueuedEmail> claimDue(Instant now, Instant stuckBefore, int limit) {
        return notifications.lockDueEmails(now, stuckBefore, limit).stream().map(n -> {
            n.setStatus(NotificationStatus.SENDING);
            n.setAttempts((short) (n.getAttempts() + 1));
            return new QueuedEmail(n.getId(), n.getEmail(), n.getTitle(), n.getBody(), n.getAttempts());
        }).toList();
    }

    @Override
    @Transactional
    public void markSent(long id, String providerMessageId, Instant sentAt) {
        notifications.findById(id).ifPresent(n -> {
            n.setStatus(NotificationStatus.SENT);
            n.setSentAt(sentAt);
            n.setProviderMessageId(truncate(providerMessageId, 100));
            n.setError(null);
        });
    }

    @Override
    @Transactional
    public void markRetry(long id, String error, Instant nextAttemptAt) {
        notifications.findById(id).ifPresent(n -> {
            n.setStatus(NotificationStatus.QUEUED);
            n.setScheduledAt(nextAttemptAt);
            n.setError(truncate(error, 500));
        });
    }

    @Override
    @Transactional
    public void markFailed(long id, String error) {
        notifications.findById(id).ifPresent(n -> {
            n.setStatus(NotificationStatus.FAILED);
            n.setError(truncate(error, 500));
        });
    }

    private static String truncate(String s, int max) { return s == null || s.length() <= max ? s : s.substring(0, max); }
}
