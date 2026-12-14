package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.DestinationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DestinationJpaRepository extends JpaRepository<DestinationJpaEntity, Long> {
    List<DestinationJpaEntity> findByStatusOrderBySortOrderAscNameAsc(com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus status);
    Optional<DestinationJpaEntity> findBySlugAndStatus(String slug, com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus status);
}
