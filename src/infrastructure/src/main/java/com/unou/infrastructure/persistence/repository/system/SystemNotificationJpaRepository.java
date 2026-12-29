package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.NotificationJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SystemNotificationJpaRepository extends JpaRepository<NotificationJpaEntity, Long> {
    List<NotificationJpaEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Optional<NotificationJpaEntity> findByIdAndUserId(Long id, Long userId);
    Optional<NotificationJpaEntity> findByIdAndUserIdAndChannel(Long id, Long userId, NotificationChannel channel);

    /** Dùng index ix_sys_notification_unread. */
    long countByUserIdAndChannelAndReadAtIsNull(Long userId, NotificationChannel channel);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE NotificationJpaEntity n SET n.readAt = :now
            WHERE n.userId = :userId AND n.channel = :channel AND n.readAt IS NULL
            """)
    int markAllRead(@Param("userId") Long userId, @Param("channel") NotificationChannel channel, @Param("now") Instant now);

    /** Khóa các email đến hạn; SKIP LOCKED để nhiều instance quét song song không gửi trùng. */
    @Query(value = """
            SELECT * FROM sys_notification
            WHERE channel = 'EMAIL' AND email IS NOT NULL
              AND ((status = 'QUEUED' AND scheduled_at <= :now)
                OR (status = 'SENDING' AND updated_at < :stuckBefore))
            ORDER BY scheduled_at, id
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<NotificationJpaEntity> lockDueEmails(@Param("now") Instant now, @Param("stuckBefore") Instant stuckBefore,
                                              @Param("limit") int limit);
}
