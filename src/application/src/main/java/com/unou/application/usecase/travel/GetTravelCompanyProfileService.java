package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetTravelCompanyProfileUseCase;
import com.unou.application.port.out.TravelCompanyProfilePort;
import com.unou.domain.model.travel.TravelCompanyProfile;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetTravelCompanyProfileService implements GetTravelCompanyProfileUseCase {
    private final TravelCompanyProfilePort companies;
    @Override public TravelCompanyProfile execute(String slug) {
        return companies.findVerifiedBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Travel company not found"));
    }
}
