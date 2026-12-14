package com.unou.presentation.rest.response.travel;

import java.util.List;

public record TravelCompanyProfileResponse(Long id, String slug, String name, String hotline, String email,
                                           String address, String logoUrl, String description,
                                           List<TourSummaryResponse> tours) {
}
