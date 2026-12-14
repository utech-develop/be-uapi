package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourDestinationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourDestinationJpaRepository extends JpaRepository<TourDestinationJpaEntity, Long> {
    List<TourDestinationJpaEntity> findByTour_Id(Long tourId);
}
