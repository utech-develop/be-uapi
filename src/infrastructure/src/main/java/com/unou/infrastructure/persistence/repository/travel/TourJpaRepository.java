package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface TourJpaRepository extends JpaRepository<TourJpaEntity, Long> {
    Optional<TourJpaEntity> findBySlugAndStatus(String slug, TourStatus status);
    java.util.List<TourJpaEntity> findByCompanyIdAndStatusOrderByNextDepartureAsc(Long companyId, TourStatus status);
    @Query("select distinct t from TourJpaEntity t where t.status = :published " +
            "and (:keyword is null or cast(function('unaccent', lower(t.title)) as string) like cast(function('unaccent', lower(concat('%', cast(:keyword as string), '%'))) as string) " +
            "or :keyword is null or exists (select td.id from TourDestinationJpaEntity td where td.tour = t and cast(function('unaccent', lower(td.destination.name)) as string) like cast(function('unaccent', lower(concat('%', cast(:keyword as string), '%'))) as string)) " +
            "or :keyword is null or exists (select c.id from CompanyJpaEntity c where c.id = t.companyId and cast(function('unaccent', lower(c.name)) as string) like cast(function('unaccent', lower(concat('%', cast(:keyword as string), '%'))) as string))) " +
            "and (:categoryId is null or t.category.id = :categoryId) " +
            "and (:destinationId is null or exists (select td.id from TourDestinationJpaEntity td where td.tour = t and td.destination.id = :destinationId)) " +
            "and (:minDays is null or t.durationDays >= :minDays) and (:maxDays is null or t.durationDays <= :maxDays) " +
            "and (:minPrice is null or t.priceFrom >= :minPrice) and (:maxPrice is null or t.priceFrom <= :maxPrice) " +
            "and (:month is null or exists (select d.id from TourDepartureJpaEntity d where d.tour = t and month(d.departDate) = :month and d.status = com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus.OPEN))")
    Page<TourJpaEntity> searchPublished(@Param("published") TourStatus published, @Param("keyword") String keyword,
            @Param("destinationId") Long destinationId, @Param("categoryId") Long categoryId,
            @Param("minDays") Short minDays, @Param("maxDays") Short maxDays,
            @Param("minPrice") Long minPrice, @Param("maxPrice") Long maxPrice,
            @Param("month") Integer month, Pageable pageable);
}
