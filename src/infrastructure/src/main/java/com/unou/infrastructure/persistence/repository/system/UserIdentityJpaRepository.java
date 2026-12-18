package com.unou.infrastructure.persistence.repository.system;

import com.unou.infrastructure.persistence.entity.system.UserIdentityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserIdentityJpaRepository extends JpaRepository<UserIdentityJpaEntity, Long> {}
