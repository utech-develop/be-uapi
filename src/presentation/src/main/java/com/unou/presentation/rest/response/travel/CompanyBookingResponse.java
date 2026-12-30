package com.unou.presentation.rest.response.travel;

import com.unou.application.dto.result.TravelResults.CompanyBookingResult;
import java.time.Instant;
import java.time.LocalDate;

public record CompanyBookingResponse(Long id, String code, Long departureId, Long tourId, Long companyId, Long userId,
        String contactName, String contactPhone, String contactEmail, short adults, short children,
        long adultPrice, long childPrice, long totalAmount, String status, Instant holdExpiresAt, Instant createdAt,
        Instant confirmedAt, Instant paidAt, LocalDate departDate, String tourTitle, String tourCode, String tourSlug,
        String note, String cancelReason, Instant ticketedAt, String eventCode) {
    public static CompanyBookingResponse from(CompanyBookingResult r) {
        var b = r.booking();
        return new CompanyBookingResponse(b.id(), b.code(), b.departureId(), b.tourId(), b.companyId(), b.userId(),
                b.contactName(), b.contactPhone(), b.contactEmail(), b.adults(), b.children(), b.adultPrice(), b.childPrice(),
                b.totalAmount(), "REQUESTED".equals(b.status()) ? "PENDING" : b.status(), b.holdExpiresAt(), b.createdAt(),
                b.confirmedAt(), b.paidAt(), r.departDate(), r.tourTitle(), r.tourCode(), r.tourSlug(), r.note(),
                r.cancelReason(), r.ticketedAt(), r.eventCode());
    }
}
