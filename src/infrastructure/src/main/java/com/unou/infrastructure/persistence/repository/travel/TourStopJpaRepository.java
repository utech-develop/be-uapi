package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourStopJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourStopJpaRepository extends JpaRepository<TourStopJpaEntity, Long> {
    List<TourStopJpaEntity> findByTourDay_Id(Long dayId);
    List<TourStopJpaEntity> findByTourDay_IdOrderBySortOrderAsc(Long dayId);
}
