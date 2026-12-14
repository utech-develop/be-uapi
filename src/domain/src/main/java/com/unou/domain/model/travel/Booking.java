package com.unou.domain.model.travel;

import java.time.Instant;

public record Booking(Long id, String code, Long departureId, Long tourId, Long companyId, Long userId,
                      String contactName, String contactPhone, String contactEmail, short adults, short children,
                      long adultPrice, long childPrice, long totalAmount, String status,
                      Instant holdExpiresAt, Instant createdAt, Instant confirmedAt, Instant paidAt) {
}
