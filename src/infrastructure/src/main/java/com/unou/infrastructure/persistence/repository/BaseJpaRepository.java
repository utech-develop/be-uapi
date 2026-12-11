package com.unou.infrastructure.persistence.repository;

import com.unou.infrastructure.persistence.entity.BaseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.UUID;

/** Common Spring Data CRUD contract for entities that extend {@link BaseJpaEntity}. */
@NoRepositoryBean
public interface BaseJpaRepository<T extends BaseJpaEntity> extends JpaRepository<T, UUID> { }
