package com.unou.presentation.rest.response.travel;

import java.util.List;

public record CompanyTourDetailResponse(CompanyTourResponse tour, String transport, String cancelPolicy,
        List<TourDetailResponse.Destination> destinations, List<TourDetailResponse.Image> images,
        List<TourDetailResponse.Day> itinerary, List<TourDetailResponse.Inclusion> inclusions,
        List<TourDetailResponse.Departure> departures) {}
