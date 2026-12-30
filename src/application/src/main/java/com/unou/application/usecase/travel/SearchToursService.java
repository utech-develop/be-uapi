package com.unou.application.usecase.travel;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.SearchToursUseCase;
import com.unou.application.port.out.TourCatalogPort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class SearchToursService implements SearchToursUseCase {
    private static final Set<String> SORTS = Set.of("priceFrom", "nextDeparture", "durationDays", "title");
    private final TourCatalogPort catalog;
    @Override public java.util.List<com.unou.application.dto.result.CompanyTourResult> forCompany(Long companyId) {
        return catalog.findByCompanyId(companyId);
    }
    @Override public PageResult<TourSummaryResult> execute(TourSearchQuery q) {
        if (q.page() < 0 || q.size() < 1 || q.size() > 100) throw new ApplicationException("Invalid page or size");
        if (q.month() != null && (q.month() < 1 || q.month() > 12)) throw new ApplicationException("Month must be between 1 and 12");
        if (q.minDays() != null && q.maxDays() != null && q.minDays() > q.maxDays()) throw new ApplicationException("minDays cannot exceed maxDays");
        if (q.minPrice() != null && q.maxPrice() != null && q.minPrice() > q.maxPrice()) throw new ApplicationException("minPrice cannot exceed maxPrice");
        String sort = SORTS.contains(q.sort()) ? q.sort() : "nextDeparture";
        PageResult<TourSummary> results = catalog.search(new TourSearchQuery(q.keyword(), q.destinationId(), q.categoryId(), q.minDays(), q.maxDays(),
                q.minPrice(), q.maxPrice(), q.month(), q.page(), q.size(), sort));
        return new PageResult<>(results.items().stream().map(TravelResultMapper::toResult).toList(), results.page(), results.size(), results.totalItems(), results.totalPages());
    }
}
