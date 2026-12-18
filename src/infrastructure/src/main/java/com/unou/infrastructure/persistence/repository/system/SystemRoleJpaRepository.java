package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.SystemRoleJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemRoleJpaRepository extends JpaRepository<SystemRoleJpaEntity, Long> {
    List<SystemRoleJpaEntity> findAllByOrderBySortOrderAscIdAsc();
}
