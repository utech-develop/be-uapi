package com.unou.infrastructure.persistence.repository.travel;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourDepartureJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourDestinationJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;

public final class TourSpecifications {
    private TourSpecifications() {}

    public static Specification<TourJpaEntity> published(TourSearchQuery filter) {
        return (tour, query, cb) -> {
            var conditions = new ArrayList<Predicate>();
            conditions.add(cb.equal(tour.get("status"), TourStatus.PUBLISHED));
            if (filter.categoryId() != null)
                conditions.add(cb.equal(tour.get("category").get("id"), filter.categoryId()));
            if (filter.minDays() != null)
                conditions.add(cb.ge(tour.get("durationDays"), filter.minDays()));
            if (filter.maxDays() != null)
                conditions.add(cb.le(tour.get("durationDays"), filter.maxDays()));
            if (filter.minPrice() != null)
                conditions.add(cb.ge(tour.get("priceFrom"), filter.minPrice()));
            if (filter.maxPrice() != null)
                conditions.add(cb.le(tour.get("priceFrom"), filter.maxPrice()));

            if (filter.destinationId() != null) {
                var destinations = query.subquery(Long.class);
                var link = destinations.from(TourDestinationJpaEntity.class);
                destinations.select(link.get("id")).where(cb.equal(link.get("tour"), tour),
                        cb.equal(link.get("destination").get("id"), filter.destinationId()));
                conditions.add(cb.exists(destinations));
            }
            if (filter.month() != null) {
                var departures = query.subquery(Long.class);
                var departure = departures.from(TourDepartureJpaEntity.class);
                var month = cb.function("date_part", Double.class, cb.literal("month"), departure.get("departDate"));
                departures.select(departure.get("id")).where(cb.equal(departure.get("tour"), tour),
                        cb.equal(month, filter.month().doubleValue()),
                        cb.equal(departure.get("status"), DepartureStatus.OPEN));
                conditions.add(cb.exists(departures));
            }
            if (filter.keyword() != null && !filter.keyword().isBlank()) {
                var pattern = normalize(cb, cb.concat(cb.literal("%"), filter.keyword().trim() + "%"));
                var destinations = query.subquery(Long.class);
                var link = destinations.from(TourDestinationJpaEntity.class);
                destinations.select(link.get("id")).where(cb.equal(link.get("tour"), tour),
                        cb.like(normalize(cb, link.get("destination").get("name")), pattern));
                var companies = query.subquery(Long.class);
                var company = companies.from(CompanyJpaEntity.class);
                companies.select(company.get("id")).where(cb.equal(company.get("id"), tour.get("companyId")),
                        cb.like(normalize(cb, company.get("name")), pattern));
                conditions.add(cb.or(cb.like(normalize(cb, tour.get("title")), pattern),
                        cb.exists(destinations), cb.exists(companies)));
            }
            return cb.and(conditions.toArray(Predicate[]::new));
        };
    }

    private static Expression<String> normalize(CriteriaBuilder cb, Expression<String> value) {
        return cb.function("unaccent", String.class, cb.lower(value));
    }
}
