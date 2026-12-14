package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventMemberJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventMemberJpaRepository extends JpaRepository<EventMemberJpaEntity, Long> {
    List<EventMemberJpaEntity> findByEvent_IdOrderByIdAsc(Long eventId);
    boolean existsByEvent_IdAndUserId(Long eventId, Long userId);
}
