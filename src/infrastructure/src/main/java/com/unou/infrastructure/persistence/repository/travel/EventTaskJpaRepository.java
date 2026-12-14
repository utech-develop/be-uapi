package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventTaskJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventTaskJpaRepository extends JpaRepository<EventTaskJpaEntity, Long> {
    List<EventTaskJpaEntity> findByEvent_IdOrderByDueAtAsc(Long eventId);
    Optional<EventTaskJpaEntity> findByIdAndEvent_Id(Long id, Long eventId);
}
