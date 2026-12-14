package com.unou.application.dto.result;

import com.unou.application.dto.result.TravelResults.TourSummaryResult;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record TourDetailResult(TourSummaryResult tour, String transport, String cancelPolicy,
                               List<Destination> destinations, List<Image> images, List<Day> itinerary,
                               List<Inclusion> inclusions, List<Departure> departures) {
    public record Destination(Long id, String slug, String name, boolean primary) {}
    public record Image(String url, String alt, short sortOrder) {}
    public record Day(short dayNo, String title, List<Stop> stops) {}
    public record Stop(LocalTime atTime, String title, short sortOrder) {}
    public record Inclusion(String kind, String content, short sortOrder) {}
    public record Departure(Long id, LocalDate date, long adultPrice, Long childPrice, short capacity, short seatsHeld, String status) {}
}
