package com.unou.application.port.in;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.result.SystemResults.Notification;

/**
 * Thông báo trong app (chuông thông báo). Mỗi thay đổi được đẩy realtime tới mọi kết nối SignalR
 * của tài khoản: {@code ReceiveNotification} khi có thông báo mới, {@code UnreadCountChanged} khi số chưa đọc đổi.
 */
public interface AppNotificationUseCase {
    /** Lưu thông báo rồi đẩy realtime sau khi giao dịch commit. */
    Notification send(SendAppNotification command);

    long unreadCount(long userId);

    /** Đánh dấu một thông báo đã đọc; false nếu không tìm thấy thông báo của tài khoản này. */
    boolean markRead(long userId, long notificationId);

    /** Đánh dấu tất cả đã đọc; trả về số thông báo vừa được đánh dấu. */
    int markAllRead(long userId);
}
