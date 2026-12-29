package com.unou.application.port.out;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.result.SystemResults.Notification;

/** Lưu trữ thông báo trong app (sys_notification, channel = APP). */
public interface AppNotificationPort {
    Notification create(SendAppNotification command);

    boolean userExists(long userId);

    long unreadCount(long userId);

    boolean markRead(long userId, long notificationId);

    int markAllRead(long userId);
}
