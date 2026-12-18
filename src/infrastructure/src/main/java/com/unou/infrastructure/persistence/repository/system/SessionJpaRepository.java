package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.SessionJpaEntity;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionJpaRepository extends JpaRepository<SessionJpaEntity, Long> {
    Optional<SessionJpaEntity> findFirstByRefreshTokenHashAndRevokedAtIsNullAndExpiresAtAfter(String hash, Instant now);
}
