package com.unou.application.usecase;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.result.SystemResults.Notification;
import com.unou.application.dto.result.SystemResults.UnreadCount;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.AppNotificationUseCase;
import com.unou.application.port.out.AppNotificationPort;
import com.unou.application.port.out.RealtimeNotificationPort;
import org.springframework.transaction.annotation.Transactional;

public class AppNotificationService implements AppNotificationUseCase {
    /** Tên phương thức phía client (connection.on(...)). FE phụ thuộc vào các tên này. */
    public static final String RECEIVE_NOTIFICATION = "ReceiveNotification";
    public static final String UNREAD_COUNT_CHANGED = "UnreadCountChanged";

    private static final int TITLE_MAX = 200;
    private static final int LINK_MAX = 500;
    private static final int REF_TYPE_MAX = 40;

    private final AppNotificationPort notifications;
    private final RealtimeNotificationPort realtime;

    public AppNotificationService(AppNotificationPort notifications, RealtimeNotificationPort realtime) {
        this.notifications = notifications;
        this.realtime = realtime;
    }

    @Override
    @Transactional
    public Notification send(SendAppNotification command) {
        validate(command);
        if (!notifications.userExists(command.userId())) throw new ResourceNotFoundException("Không tìm thấy tài khoản nhận thông báo");
        var normalized = new SendAppNotification(command.userId(), command.companyId(), command.category(),
                blankToNull(command.title()), command.body().strip(), blankToNull(command.linkUrl()),
                blankToNull(command.refType()), command.refId());
        Notification created = notifications.create(normalized);
        realtime.sendToUser(command.userId(), RECEIVE_NOTIFICATION, created);
        pushUnreadCount(command.userId());
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(long userId) {
        return notifications.unreadCount(userId);
    }

    @Override
    @Transactional
    public boolean markRead(long userId, long notificationId) {
        boolean found = notifications.markRead(userId, notificationId);
        if (found) pushUnreadCount(userId);
        return found;
    }

    @Override
    @Transactional
    public int markAllRead(long userId) {
        int changed = notifications.markAllRead(userId);
        if (changed > 0) pushUnreadCount(userId);
        return changed;
    }

    private void pushUnreadCount(long userId) {
        realtime.sendToUser(userId, UNREAD_COUNT_CHANGED, new UnreadCount(notifications.unreadCount(userId)));
    }

    private static void validate(SendAppNotification c) {
        if (c == null) throw new ApplicationException("Thiếu nội dung thông báo");
        if (c.category() == null) throw new ApplicationException("Nhóm thông báo không được để trống");
        if (c.body() == null || c.body().isBlank()) throw new ApplicationException("Nội dung thông báo không được để trống");
        if (c.title() != null && c.title().strip().length() > TITLE_MAX) throw new ApplicationException("Tiêu đề thông báo tối đa 200 ký tự");
        if (c.linkUrl() != null && c.linkUrl().strip().length() > LINK_MAX) throw new ApplicationException("Đường dẫn thông báo tối đa 500 ký tự");
        if (c.refType() != null && c.refType().strip().length() > REF_TYPE_MAX) throw new ApplicationException("Loại đối tượng liên quan tối đa 40 ký tự");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
