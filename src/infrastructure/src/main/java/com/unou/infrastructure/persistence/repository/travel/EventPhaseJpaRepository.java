package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventPhaseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventPhaseJpaRepository extends JpaRepository<EventPhaseJpaEntity, Long> {
    Optional<EventPhaseJpaEntity> findByIdAndEvent_Id(Long id, Long eventId);
    java.util.List<EventPhaseJpaEntity> findByEvent_IdOrderBySortOrderAsc(Long eventId);
}
