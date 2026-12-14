package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourImageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourImageJpaRepository extends JpaRepository<TourImageJpaEntity, Long> {
    List<TourImageJpaEntity> findByTour_Id(Long tourId);
    List<TourImageJpaEntity> findByTour_IdOrderBySortOrderAsc(Long tourId);
}
