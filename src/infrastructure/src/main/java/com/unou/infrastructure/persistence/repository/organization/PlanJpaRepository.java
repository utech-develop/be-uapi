package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.result.OrganizationResults.Plan;
import com.unou.infrastructure.persistence.entity.organization.PlanJpaEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanJpaRepository extends JpaRepository<PlanJpaEntity, Long> {
    Optional<Plan> findPlanById(long id);

    Optional<Plan> findByIdAndIsPublicTrue(long id);

    List<Plan> findByIsPublicTrueOrderBySortOrderAscIdAsc(Pageable pageable);
}
