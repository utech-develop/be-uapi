package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.NotificationTemplateJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationTemplateJpaRepository extends JpaRepository<NotificationTemplateJpaEntity, Long> {
    Optional<NotificationTemplateJpaEntity> findByCodeAndChannelAndActiveTrue(String code, NotificationChannel channel);
}
