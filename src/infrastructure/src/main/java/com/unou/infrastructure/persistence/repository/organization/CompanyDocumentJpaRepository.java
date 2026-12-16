package com.unou.infrastructure.persistence.repository.organization;

import com.unou.infrastructure.persistence.entity.organization.CompanyDocumentJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyDocumentKind;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyDocumentStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyDocumentJpaRepository extends JpaRepository<CompanyDocumentJpaEntity, Long> {
    record DocumentRow(Long id, CompanyDocumentKind kind, String fileUrl, LocalDate expiryDate,
                       CompanyDocumentStatus status, String reviewNote) {}

    List<DocumentRow> findByCompany_IdOrderByIdDesc(long companyId, Pageable pageable);
}
