package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.EventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EventJpaRepository extends JpaRepository<EventJpaEntity, Long> {
    List<EventJpaEntity> findByOwnerUserIdOrderByStartAtAsc(Long ownerUserId);
    List<EventJpaEntity> findByCompanyIdOrderByStartAtAsc(Long companyId);
    Optional<EventJpaEntity> findByCode(String code);
    Optional<EventJpaEntity> findByDeparture_Id(Long departureId);
}
