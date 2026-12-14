package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventAttendanceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventAttendanceJpaRepository extends JpaRepository<EventAttendanceJpaEntity, Long> {
    Optional<EventAttendanceJpaEntity> findByStop_IdAndParticipant_Id(Long stopId, Long participantId);
    java.util.List<EventAttendanceJpaEntity> findByEvent_IdAndStop_Id(Long eventId, Long stopId);
}
