package com.unou.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Inbound API results keep the presentation layer independent from domain models. */
public final class TravelResults {
    private TravelResults() {}
    public record DestinationResult(Long id, String slug, String name, String region, String province, String intro,
                                    String coverUrl, Integer sortOrder, String status, Instant createdAt, Instant updatedAt) {}
    public record BookingResult(Long id, String code, Long departureId, Long tourId, Long companyId, Long userId,
                                String contactName, String contactPhone, String contactEmail, short adults, short children,
                                long adultPrice, long childPrice, long totalAmount, String status,
                                Instant holdExpiresAt, Instant createdAt, Instant confirmedAt, Instant paidAt) {}
    public record CompanyBookingResult(BookingResult booking, LocalDate departDate, String tourTitle, String tourCode,
                                      String tourSlug, String note, String cancelReason, Instant ticketedAt, String eventCode) {}
    public record AttendanceResult(Long id, Long eventId, Long stopId, Long participantId, String participantName,
                                   String phone, String status, String method, Instant checkedAt, Long checkedBy) {}
    public record EventResult(Long id, Long companyId, Long ownerUserId, String code, String name, String kind,
                              Long departureId, Instant startAt, Instant endAt, String meetingPoint,
                              String contactName, String contactPhone, String status) {}
    public record GuideArticleResult(Long id, String slug, String title, String summary, String content, String coverUrl,
                                     Short readingMinutes, String categorySlug, String categoryName,
                                     String destinationSlug, String destinationName, Instant publishedAt) {}
    public record TourSummaryResult(Long id, String slug, String title, short durationDays, short durationNights,
                                    String departFrom, Long priceFrom, LocalDate nextDeparture, String categoryName,
                                    Long companyId, String status) {}
    public record CategoryResult(Long id, String slug, String name) {}
    public record TravelCompanyResult(Long id, String slug, String name, String hotline, String email,
                                      String address, String logoUrl, String description, List<TourSummaryResult> tours) {}
}
