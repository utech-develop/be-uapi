package com.unou.application.dto.result;

import java.time.Instant;

public final class SystemResults {
    private SystemResults() {}
    public record Role(long id, String code, String name, String scope, boolean builtin, int sortOrder) {}
    public record Permission(long id, String code, String name, String module, int sortOrder) {}
    public record Setting(long id, String key, String value, String settingGroup, boolean isPublic) {}
    public record Notification(long id, String channel, String category, String title, String body,
                               String linkUrl, Instant createdAt, Instant readAt) {}
    /** Số thông báo trong app chưa đọc; cũng là payload của sự kiện SignalR {@code UnreadCountChanged}. */
    public record UnreadCount(long unread) {}
}
