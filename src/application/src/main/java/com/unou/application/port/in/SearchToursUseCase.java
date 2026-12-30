package com.unou.application.port.in;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import com.unou.application.dto.result.CompanyTourResult;

public interface SearchToursUseCase {
    PageResult<TourSummaryResult> execute(TourSearchQuery query);
    java.util.List<CompanyTourResult> forCompany(Long companyId);
}
