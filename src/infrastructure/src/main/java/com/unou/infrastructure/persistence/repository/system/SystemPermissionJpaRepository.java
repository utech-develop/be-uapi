package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.SystemPermissionJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemPermissionJpaRepository extends JpaRepository<SystemPermissionJpaEntity, Long> {
    List<SystemPermissionJpaEntity> findAllByOrderBySortOrderAscIdAsc();
}
