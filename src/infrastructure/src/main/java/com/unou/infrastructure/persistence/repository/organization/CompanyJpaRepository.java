package com.unou.infrastructure.persistence.repository.organization;

import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import java.util.Optional;

public interface CompanyJpaRepository extends JpaRepository<CompanyJpaEntity, Long> {
    Optional<CompanyJpaEntity> findBySlugAndStatusAndVerificationStatus(String slug, CompanyStatus status, VerificationStatus verificationStatus);
}
