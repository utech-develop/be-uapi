package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.application.port.out.TourCatalogPort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.application.dto.result.CompanyTourResult;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.repository.travel.TourJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourDestinationJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourImageJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TourCatalogPersistenceAdapter implements TourCatalogPort {
    private final TourJpaRepository tours;
    private final TourDestinationJpaRepository destinations;
    private final TourImageJpaRepository images;

    @Override @Transactional(readOnly = true)
    public PageResult<TourSummary> search(TourSearchQuery q) {
        var page = tours.findAll(TourSpecifications.published(q),
                PageRequest.of(q.page(), q.size(), Sort.by(Sort.Direction.ASC, q.sort())));
        return new PageResult<>(page.getContent().stream().map(this::toSummary).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override @Transactional(readOnly = true)
    public java.util.List<CompanyTourResult> findByCompanyId(Long companyId) {
        return tours.findByCompanyIdOrderByUpdatedAtDesc(companyId).stream().map(t -> {
            var tourImages = images.findByTour_IdOrderBySortOrderAsc(t.getId());
            return new CompanyTourResult(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(),
                    t.getDepartFrom(), t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(),
                    t.getCompanyId(), t.getStatus().name(), t.getCode(), t.getMeetingPoint(), t.getDescription(), t.getSaleMode(),
                    t.getPrivateMinPax(), t.getPrivateRefPrice(), t.getSummary(), t.getTransport(), t.getUpdatedAt(),
                    destinations.findByTour_Id(t.getId()).stream().map(d -> d.getDestination().getName()).toList(),
                    tourImages.size(), tourImages.isEmpty() ? null : tourImages.get(0).getUrl());
        }).toList();
    }

    private TourSummary toSummary(TourJpaEntity t) {
        return new TourSummary(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(),
                t.getDepartFrom(), t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(),
                t.getCompanyId(), t.getStatus().name());
    }
}
