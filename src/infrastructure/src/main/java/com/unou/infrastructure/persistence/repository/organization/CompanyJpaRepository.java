package com.unou.infrastructure.persistence.repository.organization;

import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyJpaRepository extends JpaRepository<CompanyJpaEntity, Long> {
    Optional<CompanyJpaEntity> findBySlugAndStatusAndVerificationStatus(String slug, CompanyStatus status, VerificationStatus verificationStatus);

    Optional<CompanyJpaEntity> findFirstByOwnerUserIdOrderByIdAsc(Long ownerUserId);

    record ProfileRow(Long id, String slug, String name, String taxCode, String hotline, String email,
                      String address, String logoUrl, String description, VerificationStatus verificationStatus) {}

    Optional<ProfileRow> findProfileById(long id);

    List<ProfileRow> findByVerificationStatusOrderByCreatedAtAscIdAsc(VerificationStatus status, Pageable pageable);
}
