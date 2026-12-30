package com.unou.presentation.rest.response.travel;

import com.unou.application.dto.result.CompanyTourResult;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CompanyTourResponse(Long id, String slug, String title, short durationDays, short durationNights,
        String departFrom, Long priceFrom, LocalDate nextDeparture, String categoryName, Long companyId, String status,
        String code, String pickup, String description, String saleMode, Short minGroupSize, Long referencePrice,
        String summary, String transport, Instant updatedAt, List<String> destinationNames, int imageCount, String coverImage) {
    public static CompanyTourResponse from(CompanyTourResult r) {
        return new CompanyTourResponse(r.id(), r.slug(), r.title(), r.durationDays(), r.durationNights(), r.departFrom(),
                r.priceFrom(), r.nextDeparture(), r.categoryName(), r.companyId(), r.status(), r.code(), r.pickup(),
                r.description(), r.saleMode(), r.minGroupSize(), r.referencePrice(), r.summary(), r.transport(),
                r.updatedAt(), r.destinationNames(), r.imageCount(), r.coverImage());
    }
}
