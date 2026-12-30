package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookingJpaRepository extends JpaRepository<BookingJpaEntity, Long> {
    Optional<BookingJpaEntity> findByCodeAndContactPhone(String code, String contactPhone);
    Optional<BookingJpaEntity> findByCode(String code);
    java.util.List<BookingJpaEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
    java.util.List<BookingJpaEntity> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
}
