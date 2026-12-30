package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.result.TourDetailResult;
import com.unou.application.port.out.TourDetailPort;
import com.unou.application.mapper.TravelResultMapper;
import com.unou.domain.model.travel.TourSummary;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import com.unou.infrastructure.persistence.repository.travel.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TourDetailPersistenceAdapter implements TourDetailPort {
    private final TourJpaRepository tours;
    private final TourDestinationJpaRepository destinations;
    private final TourImageJpaRepository images;
    private final TourDayJpaRepository days;
    private final TourStopJpaRepository stops;
    private final TourInclusionJpaRepository inclusions;
    private final TourDepartureJpaRepository departures;

    @Override @Transactional(readOnly = true)
    public Optional<TourDetailResult> findPublishedBySlug(String slug) {
        return tours.findBySlugAndStatus(slug, TourStatus.PUBLISHED).map(t -> toDetail(t, false));
    }

    @Override @Transactional(readOnly = true)
    public Optional<TourDetailResult> findByCompanyIdAndSlug(Long companyId, String slug) {
        return tours.findByCompanyIdAndSlug(companyId, slug).map(t -> toDetail(t, true));
    }

    private TourDetailResult toDetail(TourJpaEntity t, boolean includeAllDepartures) {
        var places = destinations.findByTour_Id(t.getId()).stream()
                .map(d -> new TourDetailResult.Destination(d.getDestination().getId(), d.getDestination().getSlug(), d.getDestination().getName(), d.getPrimary())).toList();
        var pictures = images.findByTour_IdOrderBySortOrderAsc(t.getId()).stream()
                .map(i -> new TourDetailResult.Image(i.getUrl(), i.getAlt(), i.getSortOrder())).toList();
        var itinerary = days.findByTour_IdOrderByDayNoAsc(t.getId()).stream().map(day -> new TourDetailResult.Day(day.getDayNo(), day.getTitle(),
                stops.findByTourDay_IdOrderBySortOrderAsc(day.getId()).stream()
                        .map(s -> new TourDetailResult.Stop(s.getAtTime(), s.getTitle(), s.getSortOrder())).toList())).toList();
        var included = inclusions.findByTour_IdOrderByKindAscSortOrderAsc(t.getId()).stream()
                .map(i -> new TourDetailResult.Inclusion(i.getKind().name(), i.getContent(), i.getSortOrder())).toList();
        var departuresList = departures.findByTour_IdOrderByDepartDateAsc(t.getId()).stream()
                .filter(d -> includeAllDepartures || (d.getStatus() == DepartureStatus.OPEN && d.getDepartDate().isAfter(LocalDate.now()) && d.getSeatsHeld() < d.getCapacity()))
                .map(d -> new TourDetailResult.Departure(d.getId(), d.getDepartDate(), d.getAdultPrice(), d.getChildPrice(), d.getCapacity(), d.getSeatsHeld(), d.getStatus().name())).toList();
        TourSummary summary = new TourSummary(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(),
                t.getDepartFrom(), t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(),
                t.getCompanyId(), t.getStatus().name());
        return new TourDetailResult(TravelResultMapper.toResult(summary), t.getTransport(), t.getCancelPolicy(), places, pictures, itinerary, included, departuresList);
    }
}
