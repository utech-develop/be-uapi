package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.application.port.out.TourCatalogPort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import com.unou.infrastructure.persistence.repository.travel.TourJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TourCatalogPersistenceAdapter implements TourCatalogPort {
    private final TourJpaRepository tours;

    @Override @Transactional(readOnly = true)
    public PageResult<TourSummary> search(TourSearchQuery q) {
        var page = tours.searchPublished(TourStatus.PUBLISHED, normalize(q.keyword()), q.destinationId(), q.categoryId(),
                q.minDays(), q.maxDays(), q.minPrice(), q.maxPrice(), q.month(),
                PageRequest.of(q.page(), q.size(), Sort.by(Sort.Direction.ASC, q.sort())));
        return new PageResult<>(page.getContent().stream().map(this::toSummary).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private String normalize(String keyword) { return keyword == null || keyword.isBlank() ? null : keyword.trim(); }

    private TourSummary toSummary(TourJpaEntity t) {
        return new TourSummary(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(),
                t.getDepartFrom(), t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(),
                t.getCompanyId(), t.getStatus().name());
    }
}
