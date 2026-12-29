package com.unou.presentation.rest.controller.system.customer;

import com.unou.application.dto.result.SystemResults.Notification;
import com.unou.application.dto.result.SystemResults.UnreadCount;
import com.unou.application.port.in.AppNotificationUseCase;
import com.unou.application.port.in.SystemAdminUseCase;
import com.unou.presentation.rest.response.system.MarkAllNotificationsReadResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Chuông thông báo của tài khoản đang đăng nhập. Thông báo mới và số chưa đọc được đẩy realtime qua
 * SignalR hub {@code /hubs/notifications} (sự kiện {@code ReceiveNotification}, {@code UnreadCountChanged}).
 */
@RestController
@RequestMapping("/api/v1/system/notifications")
@RequiredArgsConstructor
public class SystemNotificationController {
    private final SystemAdminUseCase system;
    private final AppNotificationUseCase appNotifications;

    @Operation(summary = "Xem thông báo của tài khoản đang đăng nhập")
    @GetMapping public List<Notification> notifications(@RequestAttribute("authenticatedUserId") Long userId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return system.notifications(userId, page, size);
    }

    @Operation(summary = "Số thông báo trong app chưa đọc")
    @GetMapping("/unread-count") public UnreadCount unreadCount(@RequestAttribute("authenticatedUserId") Long userId) {
        return new UnreadCount(appNotifications.unreadCount(userId));
    }

    @Operation(summary = "Đánh dấu thông báo đã đọc")
    @PatchMapping("/{id}/read") public boolean markRead(@RequestAttribute("authenticatedUserId") Long userId, @PathVariable long id) {
        return appNotifications.markRead(userId, id);
    }

    @Operation(summary = "Đánh dấu tất cả thông báo trong app đã đọc")
    @PostMapping("/read-all") public MarkAllNotificationsReadResponse markAllRead(@RequestAttribute("authenticatedUserId") Long userId) {
        return new MarkAllNotificationsReadResponse(appNotifications.markAllRead(userId));
    }
}
