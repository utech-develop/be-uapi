package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourInclusionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourInclusionJpaRepository extends JpaRepository<TourInclusionJpaEntity, Long> {
    List<TourInclusionJpaEntity> findByTour_Id(Long tourId);
    List<TourInclusionJpaEntity> findByTour_IdOrderByKindAscSortOrderAsc(Long tourId);
}
