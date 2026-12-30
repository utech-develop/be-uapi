package com.unou.application.port.in;

import com.unou.application.dto.result.TourDetailResult;

public interface GetTourDetailUseCase {
    TourDetailResult execute(String slug);
    TourDetailResult executeForCompany(Long companyId, String slug);
}
