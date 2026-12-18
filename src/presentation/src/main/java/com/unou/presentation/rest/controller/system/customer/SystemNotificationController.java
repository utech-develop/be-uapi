package com.unou.presentation.rest.controller.system.customer;

import com.unou.application.dto.result.SystemResults.Notification;
import com.unou.application.port.in.SystemAdminUseCase;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/system/notifications")
@RequiredArgsConstructor
public class SystemNotificationController {
    private final SystemAdminUseCase system;

    @Operation(summary = "Xem thông báo của tài khoản đang đăng nhập")
    @GetMapping public List<Notification> notifications(@RequestAttribute("authenticatedUserId") Long userId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return system.notifications(userId, page, size);
    }

    @Operation(summary = "Đánh dấu thông báo đã đọc")
    @PatchMapping("/{id}/read") public boolean markRead(@RequestAttribute("authenticatedUserId") Long userId, @PathVariable long id) {
        return system.markNotificationRead(userId, id);
    }
}
