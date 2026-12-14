package com.unou.domain.model.travel;

import java.util.List;

public record TravelCompanyProfile(Long id, String slug, String name, String hotline, String email,
                                   String address, String logoUrl, String description, List<TourSummary> tours) {
}
