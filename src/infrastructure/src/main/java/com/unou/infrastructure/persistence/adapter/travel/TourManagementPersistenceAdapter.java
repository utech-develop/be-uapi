package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.ReviewTourCommand;
import com.unou.application.dto.command.SaveDepartureCommand;
import com.unou.application.dto.command.SaveTourCommand;
import com.unou.application.dto.command.ChangeDepartureStatusCommand;
import com.unou.application.dto.result.TourDepartureResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.TourManagementPort;
import com.unou.domain.model.travel.TourSummary;
import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import com.unou.infrastructure.persistence.entity.travel.TourCategoryJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourDepartureJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourCategoryJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourDepartureJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TourManagementPersistenceAdapter implements TourManagementPort {
    private final TourJpaRepository tours;
    private final TourCategoryJpaRepository categories;
    private final TourDepartureJpaRepository departures;
    private final CompanyJpaRepository companies;

    @Override @Transactional
    public TourSummary save(SaveTourCommand c) {
        CompanyJpaEntity company = companies.findById(c.companyId()).orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        if (company.getStatus() != CompanyStatus.ACTIVE || company.getVerificationStatus() != VerificationStatus.VERIFIED)
            throw new ApplicationException("Only verified and active companies can publish tours");
        TourJpaEntity entity;
        if (c.id() == null) {
            entity = new TourJpaEntity(); entity.setCompanyId(c.companyId()); entity.setCreatedBy(c.actorUserId());
            entity.setStatus(TourStatus.DRAFT);
        } else {
            entity = tours.findById(c.id()).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
            if (!entity.getCompanyId().equals(c.companyId())) throw new ResourceNotFoundException("Tour not found");
            if (entity.getStatus() != TourStatus.DRAFT && entity.getStatus() != TourStatus.REJECTED)
                throw new ApplicationException("Only draft or rejected tours can be edited");
            entity.setStatus(TourStatus.DRAFT);
        }
        entity.setCategory(c.categoryId() == null ? null : categories.findById(c.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Tour category not found")));
        entity.setSlug(c.slug().trim().toLowerCase()); entity.setTitle(c.title().trim());
        entity.setDurationDays(c.durationDays()); entity.setDurationNights(c.durationNights()); entity.setDepartFrom(c.departFrom().trim());
        entity.setTransport(c.transport()); entity.setCancelPolicy(c.cancelPolicy()); entity.setDescription(c.description());
        entity.setUpdatedBy(c.actorUserId());
        return toSummary(tours.save(entity));
    }

    @Override @Transactional
    public TourSummary submit(Long tourId, Long actorUserId) {
        TourJpaEntity t = tours.findById(tourId).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
        if (t.getStatus() != TourStatus.DRAFT && t.getStatus() != TourStatus.REJECTED) throw new ApplicationException("Only draft or rejected tours can be submitted");
        CompanyJpaEntity company = companies.findById(t.getCompanyId()).orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        if (company.getStatus() != CompanyStatus.ACTIVE || company.getVerificationStatus() != VerificationStatus.VERIFIED)
            throw new ApplicationException("Only verified and active companies can publish tours");
        t.setStatus(TourStatus.PENDING); t.setUpdatedBy(actorUserId);
        return toSummary(tours.save(t));
    }

    @Override @Transactional
    public TourSummary review(ReviewTourCommand c) {
        TourJpaEntity t = tours.findById(c.tourId()).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
        if (t.getStatus() != TourStatus.PENDING) throw new ApplicationException("Only pending tours can be reviewed");
        t.setStatus(c.approved() ? TourStatus.PUBLISHED : TourStatus.REJECTED); t.setReviewedBy(c.reviewerId());
        t.setReviewedAt(Instant.now()); t.setReviewNote(c.approved() ? null : c.reviewNote());
        t.setPublishedAt(c.approved() ? Instant.now() : null); t.setUpdatedBy(c.reviewerId());
        return toSummary(tours.save(t));
    }

    @Override @Transactional
    public TourDepartureResult saveDeparture(SaveDepartureCommand c) {
        TourJpaEntity tour = tours.findById(c.tourId()).orElseThrow(() -> new ResourceNotFoundException("Tour not found"));
        if (tour.getStatus() == TourStatus.PUBLISHED) throw new ApplicationException("Published tour departures cannot be changed through this endpoint");
        TourDepartureJpaEntity d;
        if (c.id() == null) { d = new TourDepartureJpaEntity(); d.setTour(tour); d.setCreatedBy(c.actorUserId()); d.setStatus(DepartureStatus.OPEN); }
        else {
            d = departures.findById(c.id()).orElseThrow(() -> new ResourceNotFoundException("Departure not found"));
            if (!d.getTour().getId().equals(c.tourId())) throw new ResourceNotFoundException("Departure not found");
            if (d.getSeatsHeld() > c.capacity()) throw new ApplicationException("Capacity cannot be lower than seats already held");
        }
        if (!c.departDate().isAfter(LocalDate.now())) throw new ApplicationException("Departure date must be in the future");
        d.setDepartDate(c.departDate()); d.setAdultPrice(c.adultPrice()); d.setChildPrice(c.childPrice());
        d.setCapacity(c.capacity()); d.setDescription(c.description()); d.setUpdatedBy(c.actorUserId());
        d = departures.save(d); refreshPriceCache(tour);
        return toDeparture(d);
    }

    @Override @Transactional
    public TourDepartureResult changeDepartureStatus(ChangeDepartureStatusCommand c) {
        TourDepartureJpaEntity d = departures.findById(c.departureId()).orElseThrow(() -> new ResourceNotFoundException("Departure not found"));
        if (!d.getTour().getId().equals(c.tourId())) throw new ResourceNotFoundException("Departure not found");
        DepartureStatus target = DepartureStatus.valueOf(c.status());
        if (d.getStatus() == DepartureStatus.CANCELLED && target != DepartureStatus.CANCELLED)
            throw new ApplicationException("Cancelled departure cannot be reopened");
        if (target == DepartureStatus.CANCELLED && d.getSeatsHeld() > 0)
            throw new ApplicationException("Cannot cancel a departure with active bookings");
        d.setStatus(target); d.setUpdatedBy(c.actorUserId()); d = departures.save(d); refreshPriceCache(d.getTour());
        return toDeparture(d);
    }

    @Override @Transactional(readOnly = true)
    public List<TourDepartureResult> listDepartures(Long tourId) {
        if (!tours.existsById(tourId)) throw new ResourceNotFoundException("Tour not found");
        return departures.findByTour_IdOrderByDepartDateAsc(tourId).stream().map(this::toDeparture).toList();
    }

    private void refreshPriceCache(TourJpaEntity tour) {
        List<TourDepartureJpaEntity> open = departures.findByTour_IdOrderByDepartDateAsc(tour.getId()).stream()
                .filter(d -> d.getStatus() == DepartureStatus.OPEN && d.getDepartDate().isAfter(LocalDate.now())).toList();
        tour.setPriceFrom(open.stream().map(TourDepartureJpaEntity::getAdultPrice).min(Comparator.naturalOrder()).orElse(null));
        tour.setNextDeparture(open.stream().filter(d -> d.getSeatsHeld() < d.getCapacity()).map(TourDepartureJpaEntity::getDepartDate).min(Comparator.naturalOrder()).orElse(null));
        tours.save(tour);
    }
    private TourSummary toSummary(TourJpaEntity t) {
        return new TourSummary(t.getId(), t.getSlug(), t.getTitle(), t.getDurationDays(), t.getDurationNights(), t.getDepartFrom(),
                t.getPriceFrom(), t.getNextDeparture(), t.getCategory() == null ? null : t.getCategory().getName(), t.getCompanyId(), t.getStatus().name());
    }
    private TourDepartureResult toDeparture(TourDepartureJpaEntity d) {
        return new TourDepartureResult(d.getId(), d.getTour().getId(), d.getDepartDate(), d.getAdultPrice(), d.getChildPrice(),
                d.getCapacity(), d.getSeatsHeld(), d.getStatus().name());
    }
}
