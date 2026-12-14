package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourDepartureJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TourDepartureJpaRepository extends JpaRepository<TourDepartureJpaEntity, Long> {
    java.util.List<TourDepartureJpaEntity> findByTour_IdOrderByDepartDateAsc(Long tourId);
    @Modifying
    @Query("update TourDepartureJpaEntity d set d.seatsHeld = d.seatsHeld + :count, d.version = d.version + 1 where d.id = :id and d.status = :open and d.seatsHeld + :count <= d.capacity")
    int holdSeats(@Param("id") Long id, @Param("count") short count, @Param("open") DepartureStatus open);

    @Modifying
    @Query("update TourDepartureJpaEntity d set d.seatsHeld = d.seatsHeld - :count, d.version = d.version + 1 where d.id = :id and d.seatsHeld >= :count")
    int releaseSeats(@Param("id") Long id, @Param("count") short count);
}
