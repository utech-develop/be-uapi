package com.unou.application.usecase;

import com.unou.application.dto.result.SystemResults.*;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.SystemAdminUseCase;
import com.unou.application.port.out.SystemAdminPort;
import java.util.List;

public class SystemAdminService implements SystemAdminUseCase {
    private final SystemAdminPort port;
    public SystemAdminService(SystemAdminPort port) { this.port = port; }
    @Override public List<Role> roles() { return port.roles(); }
    @Override public List<Permission> permissions() { return port.permissions(); }
    @Override public List<Setting> settings() { return port.settings(); }
    @Override public Setting saveSetting(String key, String value, String group, boolean isPublic) {
        if (key == null || key.isBlank() || value == null || value.isBlank()) throw new ApplicationException("Khóa và giá trị cài đặt không được để trống");
        return port.saveSetting(key.strip(), value, group, isPublic);
    }
    @Override public List<Notification> notifications(long userId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ApplicationException("Phân trang không hợp lệ");
        return port.notifications(userId, page, size);
    }
    @Override public boolean markNotificationRead(long userId, long notificationId) {
        return port.markNotificationRead(userId, notificationId);
    }
}
