package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventReminderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventReminderJpaRepository extends JpaRepository<EventReminderJpaEntity, Long> {
    List<EventReminderJpaEntity> findByEvent_IdOrderByScheduledAtAsc(Long eventId);
    Optional<EventReminderJpaEntity> findByIdAndEvent_Id(Long id, Long eventId);
}
