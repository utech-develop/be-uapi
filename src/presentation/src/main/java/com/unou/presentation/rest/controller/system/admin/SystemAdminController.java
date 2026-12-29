package com.unou.presentation.rest.controller.system.admin;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.result.SystemResults.*;
import com.unou.application.port.in.AppNotificationUseCase;
import com.unou.application.port.in.SystemAdminUseCase;
import com.unou.presentation.rest.request.system.SendNotificationRequest;
import com.unou.presentation.rest.request.system.SettingUpsertRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/system/admin")
@RequiredArgsConstructor
public class SystemAdminController {
    private final SystemAdminUseCase system;
    private final AppNotificationUseCase appNotifications;

    @Operation(summary = "Danh sách vai trò hệ thống và doanh nghiệp")
    @GetMapping("/roles") public List<Role> roles() { return system.roles(); }

    @Operation(summary = "Danh sách quyền thao tác trong hệ thống")
    @GetMapping("/permissions") public List<Permission> permissions() { return system.permissions(); }

    @Operation(summary = "Danh sách cài đặt hệ thống")
    @GetMapping("/settings") public List<Setting> settings() { return system.settings(); }

    @Operation(summary = "Tạo hoặc cập nhật một cài đặt hệ thống")
    @PutMapping("/settings/{key}") public Setting saveSetting(@PathVariable String key, @Valid @RequestBody SettingUpsertRequest request) {
        return system.saveSetting(key, request.value(), request.settingGroup(), request.isPublic());
    }

    @Operation(summary = "Gửi thông báo trong app cho một tài khoản (đẩy realtime qua SignalR)")
    @PostMapping("/notifications") @ResponseStatus(HttpStatus.CREATED)
    public Notification sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        return appNotifications.send(new SendAppNotification(request.userId(), request.companyId(), request.category(),
                request.title(), request.body(), request.linkUrl(), request.refType(), request.refId()));
    }
}
