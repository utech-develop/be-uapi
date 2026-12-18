package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.SystemSettingJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemSettingJpaRepository extends JpaRepository<SystemSettingJpaEntity, Long> {
    Optional<SystemSettingJpaEntity> findByKey(String key);
}
