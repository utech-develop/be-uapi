package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.BookingStatusLogJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingStatusLogJpaRepository extends JpaRepository<BookingStatusLogJpaEntity, Long> {
}
