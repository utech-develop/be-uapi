package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record BookingResponse(Long id, String code, Long departureId, Long tourId, Long companyId, Long userId,
                              String contactName, String contactPhone, String contactEmail, short adults, short children,
                              long adultPrice, long childPrice, long totalAmount, String status,
                              Instant holdExpiresAt, Instant createdAt, Instant confirmedAt, Instant paidAt) {
}
