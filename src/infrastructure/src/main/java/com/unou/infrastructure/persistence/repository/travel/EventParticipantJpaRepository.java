package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventParticipantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EventParticipantJpaRepository extends JpaRepository<EventParticipantJpaEntity, Long> {
    Optional<EventParticipantJpaEntity> findByTicketCodeAndEvent_Id(String ticketCode, Long eventId);
    Optional<EventParticipantJpaEntity> findByIdAndEvent_Id(Long id, Long eventId);
    java.util.List<EventParticipantJpaEntity> findByEvent_IdOrderByFullNameAsc(Long eventId);
}
