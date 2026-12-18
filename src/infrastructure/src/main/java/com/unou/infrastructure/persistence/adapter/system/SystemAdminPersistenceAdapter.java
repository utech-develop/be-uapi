package com.unou.infrastructure.persistence.adapter.system;

import com.unou.application.dto.result.SystemResults.*;
import com.unou.application.port.out.SystemAdminPort;
import com.unou.application.exception.ApplicationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unou.infrastructure.persistence.entity.system.SystemSettingJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.SystemSettingGroup;
import com.unou.infrastructure.persistence.repository.system.SystemRoleJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemPermissionJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemSettingJpaRepository;
import com.unou.infrastructure.persistence.repository.system.SystemNotificationJpaRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SystemAdminPersistenceAdapter implements SystemAdminPort {
    private final SystemRoleJpaRepository roles;
    private final SystemPermissionJpaRepository permissions;
    private final SystemSettingJpaRepository settings;
    private final SystemNotificationJpaRepository notifications;
    private final ObjectMapper objectMapper;

    @Override public List<Role> roles() {
        return roles.findAllByOrderBySortOrderAscIdAsc().stream().map(r -> new Role(r.getId(), r.getCode(), r.getName(), r.getScope().name(), r.isBuiltin(), r.getSortOrder())).toList();
    }
    @Override public List<Permission> permissions() {
        return permissions.findAllByOrderBySortOrderAscIdAsc().stream().map(p -> new Permission(p.getId(), p.getCode(), p.getName(), p.getModule(), p.getSortOrder())).toList();
    }
    @Override public List<Setting> settings() { return settings.findAll().stream().map(this::setting).toList(); }
    @Override public Setting saveSetting(String key, String value, String settingGroup, boolean isPublic) {
        var entity = settings.findByKey(key).orElseGet(SystemSettingJpaEntity::new);
        try {
            entity.setKey(key); entity.setValue(objectMapper.readTree(value)); entity.setSettingGroup(SystemSettingGroup.valueOf(settingGroup)); entity.setPublic(isPublic);
            return setting(settings.save(entity));
        } catch (Exception e) { throw new ApplicationException("Giá trị cài đặt phải là JSON hợp lệ hoặc nhóm cài đặt không hợp lệ", e); }
    }
    @Override public List<Notification> notifications(long userId, int page, int size) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size)).stream()
                .map(n -> new Notification(n.getId(), n.getChannel().name(), n.getCategory().name(), n.getTitle(), n.getBody(), n.getLinkUrl(), n.getCreatedAt(), n.getReadAt())).toList();
    }
    @Override public boolean markNotificationRead(long userId, long notificationId) {
        var notification = notifications.findByIdAndUserId(notificationId, userId).orElse(null);
        if (notification == null) return false;
        if (notification.getReadAt() == null) notification.setReadAt(Instant.now());
        notifications.save(notification);
        return true;
    }
    private Setting setting(SystemSettingJpaEntity s) { return new Setting(s.getId(), s.getKey(), s.getValue().toString(), s.getSettingGroup().name(), s.isPublic()); }
}
