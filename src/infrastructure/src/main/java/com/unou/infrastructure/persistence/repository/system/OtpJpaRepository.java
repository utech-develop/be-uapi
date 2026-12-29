package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.OtpJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.OtpPurpose;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public interface OtpJpaRepository extends JpaRepository<OtpJpaEntity, Long> {
    long countByPhoneAndIpAndCreatedAtAfter(String phone, java.net.InetAddress ip, Instant since);
    Optional<OtpJpaEntity> findFirstByPhoneAndPurposeAndConsumedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(String phone, OtpPurpose purpose, Instant now);
    long countByEmailAndIpAndCreatedAtAfter(String email, java.net.InetAddress ip, Instant since);
    Optional<OtpJpaEntity> findFirstByEmailAndPurposeAndConsumedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(String email, OtpPurpose purpose, Instant now);
    @Modifying @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query("update OtpJpaEntity o set o.attempts=o.attempts+1 where o.id=:id") int incrementAttempts(@Param("id") long id);
    @Modifying @Query("update OtpJpaEntity o set o.consumedAt=:now where o.id=:id and o.consumedAt is null") int consume(@Param("id") long id, @Param("now") Instant now);
}
