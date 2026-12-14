package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourDayJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TourDayJpaRepository extends JpaRepository<TourDayJpaEntity, Long> {
    List<TourDayJpaEntity> findByTour_Id(Long tourId);
    List<TourDayJpaEntity> findByTour_IdOrderByDayNoAsc(Long tourId);
}
