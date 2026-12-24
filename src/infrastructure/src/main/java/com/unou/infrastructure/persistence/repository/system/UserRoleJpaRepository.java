package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.UserRoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleJpaRepository extends JpaRepository<UserRoleJpaEntity, Long> {}
