package com.unou.application.mapper;

import com.unou.application.dto.result.TravelResults.*;
import com.unou.domain.model.travel.*;
import java.util.List;

/** Maps domain outputs to application results consumed by driving adapters. */
public final class TravelResultMapper {
    private TravelResultMapper() {}
    public static DestinationResult toResult(Destination x) { return new DestinationResult(x.id(), x.slug(), x.name(), x.region(), x.province(), x.intro(), x.coverUrl(), x.sortOrder(), x.status(), x.createdAt(), x.updatedAt()); }
    public static BookingResult toResult(Booking x) { return new BookingResult(x.id(), x.code(), x.departureId(), x.tourId(), x.companyId(), x.userId(), x.contactName(), x.contactPhone(), x.contactEmail(), x.adults(), x.children(), x.adultPrice(), x.childPrice(), x.totalAmount(), x.status(), x.holdExpiresAt(), x.createdAt(), x.confirmedAt(), x.paidAt()); }
    public static AttendanceResult toResult(AttendanceRecord x) { return new AttendanceResult(x.id(), x.eventId(), x.stopId(), x.participantId(), x.participantName(), x.phone(), x.status(), x.method(), x.checkedAt(), x.checkedBy()); }
    public static EventResult toResult(TravelEvent x) { return new EventResult(x.id(), x.companyId(), x.ownerUserId(), x.code(), x.name(), x.kind(), x.departureId(), x.startAt(), x.endAt(), x.meetingPoint(), x.contactName(), x.contactPhone(), x.status()); }
    public static GuideArticleResult toResult(GuideArticle x) { return new GuideArticleResult(x.id(), x.slug(), x.title(), x.summary(), x.content(), x.coverUrl(), x.readingMinutes(), x.categorySlug(), x.categoryName(), x.destinationSlug(), x.destinationName(), x.publishedAt()); }
    public static TourSummaryResult toResult(TourSummary x) { return new TourSummaryResult(x.id(), x.slug(), x.title(), x.durationDays(), x.durationNights(), x.departFrom(), x.priceFrom(), x.nextDeparture(), x.categoryName(), x.companyId(), x.status()); }
    public static CategoryResult toResult(TravelCategory x) { return new CategoryResult(x.id(), x.slug(), x.name()); }
    public static TravelCompanyResult toResult(TravelCompanyProfile x) { return new TravelCompanyResult(x.id(), x.slug(), x.name(), x.hotline(), x.email(), x.address(), x.logoUrl(), x.description(), x.tours().stream().map(TravelResultMapper::toResult).toList()); }
    public static List<BookingResult> toBookings(List<Booking> xs) { return xs.stream().map(TravelResultMapper::toResult).toList(); }
}
