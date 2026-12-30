package com.unou.application.usecase.travel;

import com.unou.application.dto.result.TourDetailResult;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetTourDetailUseCase;
import com.unou.application.port.out.TourDetailPort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetTourDetailService implements GetTourDetailUseCase {
    private final TourDetailPort details;
    @Override public TourDetailResult execute(String slug) {
        return details.findPublishedBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
    }
    @Override public TourDetailResult executeForCompany(Long companyId, String slug) {
        return details.findByCompanyIdAndSlug(companyId, slug).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
    }
}
