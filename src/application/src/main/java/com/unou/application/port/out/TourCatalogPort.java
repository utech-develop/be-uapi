package com.unou.application.port.out;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.domain.model.travel.TourSummary;
import com.unou.application.dto.result.CompanyTourResult;
import java.util.List;

public interface TourCatalogPort {
    PageResult<TourSummary> search(TourSearchQuery query);
    List<CompanyTourResult> findByCompanyId(Long companyId);
}
