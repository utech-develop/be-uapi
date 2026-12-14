package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventStopJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventStopJpaRepository extends JpaRepository<EventStopJpaEntity, Long> {
    Optional<EventStopJpaEntity> findByIdAndEvent_Id(Long id, Long eventId);
    java.util.List<EventStopJpaEntity> findByEvent_IdOrderBySortOrderAsc(Long eventId);
}
