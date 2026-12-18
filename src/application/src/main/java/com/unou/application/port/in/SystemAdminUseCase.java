package com.unou.application.port.in;

import com.unou.application.dto.result.SystemResults.*;
import java.util.List;

public interface SystemAdminUseCase {
    List<Role> roles();
    List<Permission> permissions();
    List<Setting> settings();
    Setting saveSetting(String key, String value, String settingGroup, boolean isPublic);
    List<Notification> notifications(long userId, int page, int size);
    boolean markNotificationRead(long userId, long notificationId);
}
