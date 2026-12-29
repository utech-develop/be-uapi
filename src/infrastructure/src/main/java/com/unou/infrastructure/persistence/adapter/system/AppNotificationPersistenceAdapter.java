package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.result.SystemResults.Notification;
import com.unou.application.port.out.AppNotificationPort;
import com.unou.infrastructure.persistence.entity.system.NotificationJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationCategory;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationStatus;
import com.unou.infrastructure.persistence.repository.system.SystemNotificationJpaRepository;
import com.unou.infrastructure.persistence.repository.system.UserJpaRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Thông báo trong app: sys_notification với channel = APP, gửi ngay (status = SENT). */
@Component
@RequiredArgsConstructor
public class AppNotificationPersistenceAdapter implements AppNotificationPort {
    private final SystemNotificationJpaRepository notifications;
    private final UserJpaRepository users;

    @Override
    @Transactional
    public Notification create(SendAppNotification command) {
        Instant now = Instant.now();
        var n = new NotificationJpaEntity();
        n.setChannel(NotificationChannel.APP);
        n.setCategory(NotificationCategory.valueOf(command.category().name()));
        n.setUserId(command.userId());
        n.setCompanyId(command.companyId());
        n.setTitle(command.title());
        n.setBody(command.body());
        n.setLinkUrl(command.linkUrl());
        n.setRefType(command.refType());
        n.setRefId(command.refId());
        n.setStatus(NotificationStatus.SENT);
        n.setScheduledAt(now);
        n.setSentAt(now);
        var saved = notifications.saveAndFlush(n);
        return new Notification(saved.getId(), saved.getChannel().name(), saved.getCategory().name(), saved.getTitle(),
                saved.getBody(), saved.getLinkUrl(), saved.getCreatedAt(), saved.getReadAt());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean userExists(long userId) {
        return users.existsById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(long userId) {
        return notifications.countByUserIdAndChannelAndReadAtIsNull(userId, NotificationChannel.APP);
    }

    @Override
    @Transactional
    public boolean markRead(long userId, long notificationId) {
        var n = notifications.findByIdAndUserId(notificationId, userId).orElse(null);
        if (n == null) return false;
        if (n.getReadAt() == null) {
            n.setReadAt(Instant.now());
            notifications.saveAndFlush(n);
        }
        return true;
    }

    @Override
    @Transactional
    public int markAllRead(long userId) {
        return notifications.markAllRead(userId, NotificationChannel.APP, Instant.now());
    }
}
