package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetTravelCompanyProfileUseCase;
import com.unou.application.port.out.TravelCompanyProfilePort;
import com.unou.domain.model.travel.TravelCompanyProfile;
import com.unou.application.dto.result.TravelResults.TravelCompanyResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetTravelCompanyProfileService implements GetTravelCompanyProfileUseCase {
    private final TravelCompanyProfilePort companies;
    @Override public TravelCompanyResult execute(String slug) {
        return companies.findVerifiedBySlug(slug).map(TravelResultMapper::toResult)
                .orElseThrow(() -> new ResourceNotFoundException("Travel company not found"));
    }
}
