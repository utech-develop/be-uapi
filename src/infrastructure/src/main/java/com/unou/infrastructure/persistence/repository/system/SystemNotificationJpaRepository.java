package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.NotificationJpaEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemNotificationJpaRepository extends JpaRepository<NotificationJpaEntity, Long> {
    List<NotificationJpaEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Optional<NotificationJpaEntity> findByIdAndUserId(Long id, Long userId);
}
