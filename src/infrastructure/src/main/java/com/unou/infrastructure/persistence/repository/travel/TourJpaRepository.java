package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TourJpaRepository extends JpaRepository<TourJpaEntity, Long>, JpaSpecificationExecutor<TourJpaEntity> {
    Optional<TourJpaEntity> findBySlugAndStatus(String slug, TourStatus status);
    @EntityGraph(attributePaths = "category")
    Optional<TourJpaEntity> findByCompanyIdAndSlug(Long companyId, String slug);

    @EntityGraph(attributePaths = "category")
    List<TourJpaEntity> findByCompanyIdOrderByUpdatedAtDesc(Long companyId);

    @EntityGraph(attributePaths = "category")
    List<TourJpaEntity> findByCompanyIdAndStatusOrderByNextDepartureAsc(Long companyId, TourStatus status);

    @Override
    @EntityGraph(attributePaths = "category")
    Page<TourJpaEntity> findAll(Specification<TourJpaEntity> spec, Pageable pageable);
}
