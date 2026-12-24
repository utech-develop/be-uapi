package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.SignupJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.SignupStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignupJpaRepository extends JpaRepository<SignupJpaEntity, Long> {
    Optional<SignupJpaEntity> findFirstByPhoneAndStatusOrderByCreatedAtDesc(String phone, SignupStatus status);
}
