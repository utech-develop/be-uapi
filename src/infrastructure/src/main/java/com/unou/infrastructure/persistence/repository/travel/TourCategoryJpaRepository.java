package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourCategoryJpaRepository extends JpaRepository<TourCategoryJpaEntity, Long> {
    java.util.List<TourCategoryJpaEntity> findAllByOrderByNameAsc();
}
