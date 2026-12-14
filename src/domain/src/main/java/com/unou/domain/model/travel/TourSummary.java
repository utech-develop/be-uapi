package com.unou.domain.model.travel;

import java.time.LocalDate;

public record TourSummary(Long id, String slug, String title, short durationDays, short durationNights,
                          String departFrom, Long priceFrom, LocalDate nextDeparture, String categoryName,
                          Long companyId, String status) {
}
