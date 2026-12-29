package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.UserJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {
    Optional<UserJpaEntity> findByPhone(String phone);
    boolean existsByEmailIgnoreCase(String email);
    java.util.List<UserJpaEntity> findAllByEmailIgnoreCase(String email);
}
