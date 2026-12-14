package com.unou.application.port.in;

import com.unou.application.dto.query.TourSearchQuery;
import com.unou.application.dto.result.PageResult;
import com.unou.domain.model.travel.TourSummary;

public interface SearchToursUseCase { PageResult<TourSummary> execute(TourSearchQuery query); }
