package com.unou.presentation.rest.response.travel;

import java.time.LocalDate;

public record TourSummaryResponse(Long id, String slug, String title, short durationDays, short durationNights,
                                 String departFrom, Long priceFrom, LocalDate nextDeparture, String categoryName,
                                 Long companyId, String status) {
}
