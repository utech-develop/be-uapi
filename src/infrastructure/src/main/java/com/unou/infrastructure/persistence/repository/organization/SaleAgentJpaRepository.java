package com.unou.infrastructure.persistence.repository.organization;

import com.unou.infrastructure.persistence.entity.organization.SaleAgentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleAgentJpaRepository extends JpaRepository<SaleAgentJpaEntity, Long> {}
