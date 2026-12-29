package com.unou.application.dto.command;

/** Lệnh tạo thông báo trong app (sys_notification, channel = APP) và đẩy realtime qua SignalR. */
public final class AppNotificationCommands {
    private AppNotificationCommands() {}

    /**
     * Thông báo gửi cho một tài khoản.
     *
     * @param category nhóm thông báo; dùng lại {@link EmailCategory} vì cùng CHECK category của sys_notification
     * @param linkUrl  đường dẫn FE mở khi bấm vào thông báo (có thể trống)
     * @param refType  loại đối tượng liên quan, ví dụ {@code BOOKING} (có thể trống)
     */
    public record SendAppNotification(long userId, Long companyId, EmailCategory category, String title, String body,
                                      String linkUrl, String refType, Long refId) {}
}
