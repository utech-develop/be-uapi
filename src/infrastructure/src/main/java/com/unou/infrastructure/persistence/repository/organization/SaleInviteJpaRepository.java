package com.unou.infrastructure.persistence.repository.organization;

import com.unou.infrastructure.persistence.entity.organization.SaleInviteJpaEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleInviteJpaRepository extends JpaRepository<SaleInviteJpaEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from SaleInviteJpaEntity i where i.code=:code")
    Optional<SaleInviteJpaEntity> lockByCode(@Param("code") String code);
}
