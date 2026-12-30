package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.application.dto.result.TravelResults.CompanyBookingResult;
import com.unou.application.dto.command.TicketBookingCommand;
import com.unou.application.mapper.TravelResultMapper;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import com.unou.infrastructure.persistence.entity.travel.BookingJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.BookingStatusLogJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.TourDepartureJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.BookingStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;
import com.unou.infrastructure.persistence.repository.travel.BookingJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.BookingStatusLogJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourDepartureJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookingPersistenceAdapter implements BookingRepositoryPort {
    private final BookingJpaRepository bookings;
    private final TourDepartureJpaRepository departures;
    private final BookingStatusLogJpaRepository logs;
    private final EventJpaRepository events;

    @Override @Transactional
    public Booking create(CreateBookingCommand command) {
        TourDepartureJpaEntity departure = departures.findById(command.departureId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour departure not found"));
        int guestCount = Math.addExact((int) command.adults(), command.children());
        if (guestCount > Short.MAX_VALUE) throw new ApplicationException("Guest count exceeds supported capacity");
        short guests = (short) guestCount;
        if (departure.getDepartDate().isBefore(LocalDate.now()) || departures.holdSeats(departure.getId(), guests, DepartureStatus.OPEN) == 0)
            throw new ApplicationException("Departure is closed or has insufficient seats");
        long adultPrice = departure.getAdultPrice();
        long childPrice = Optional.ofNullable(departure.getChildPrice()).orElse(0L);
        long total = Math.addExact(Math.multiplyExact(adultPrice, command.adults()), Math.multiplyExact(childPrice, command.children()));
        BookingJpaEntity entity = new BookingJpaEntity();
        entity.setCode("UNU-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        entity.setDeparture(departure);
        entity.setTour(departure.getTour());
        entity.setCompanyId(departure.getTour().getCompanyId());
        entity.setUserId(command.userId());
        entity.setContactName(command.contactName().trim());
        entity.setContactPhone(command.contactPhone().trim());
        entity.setContactEmail(command.contactEmail());
        entity.setAdults(command.adults()); entity.setChildren(command.children());
        entity.setAdultPrice(adultPrice); entity.setChildPrice(childPrice); entity.setTotalAmount(total);
        entity.setStatus(BookingStatus.REQUESTED); entity.setDescription(command.description());
        entity.setCreatedBy(command.userId());
        entity = bookings.save(entity);
        saveLog(entity, null, BookingStatus.REQUESTED, command.userId());
        return toDomain(entity);
    }

    @Override @Transactional(readOnly = true)
    public Optional<Booking> findByCodeAndPhone(String code, String phone) {
        return bookings.findByCodeAndContactPhone(code, phone).map(this::toDomain);
    }

    @Override @Transactional(readOnly = true)
    public java.util.List<Booking> findByUserId(Long userId) {
        return bookings.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDomain).toList();
    }

    @Override @Transactional(readOnly = true)
    public java.util.List<CompanyBookingResult> findByCompanyId(Long companyId) {
        return bookings.findByCompanyIdOrderByCreatedAtDesc(companyId).stream().map(e ->
                new CompanyBookingResult(TravelResultMapper.toResult(toDomain(e)), e.getDeparture().getDepartDate(),
                        e.getTour().getTitle(), e.getTour().getCode(), e.getTour().getSlug(), e.getDescription(),
                        e.getCancelReason(), e.getStatus() == BookingStatus.TICKETED ? e.getUpdatedAt() : null,
                        e.getEvent() == null ? events.findByDeparture_Id(e.getDeparture().getId()).map(event -> event.getCode()).orElse(null) : e.getEvent().getCode())).toList();
    }

    @Override @Transactional
    public Booking ticket(TicketBookingCommand command) {
        BookingJpaEntity entity = bookings.findByCodeAndContactPhone(command.code(), command.phone())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (entity.getStatus() != BookingStatus.PAID) throw new ApplicationException("Only paid bookings can be ticketed");
        var event = events.findByDeparture_Id(entity.getDeparture().getId())
                .orElseThrow(() -> new ApplicationException("Create the departure group before ticketing this booking"));
        entity.setEvent(event);
        entity.setStatus(BookingStatus.TICKETED);
        entity.setUpdatedBy(command.actorUserId());
        entity = bookings.save(entity);
        saveLog(entity, BookingStatus.PAID, BookingStatus.TICKETED, command.actorUserId());
        return toDomain(entity);
    }

    @Override @Transactional
    public Booking changeStatus(ChangeBookingStatusCommand command) {
        BookingJpaEntity entity = bookings.findByCode(command.code())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        BookingStatus target = BookingStatus.valueOf(command.targetStatus());
        BookingStatus previous = entity.getStatus();
        if (!allowed(previous, target)) throw new ApplicationException("Invalid booking status transition");
        if (target == BookingStatus.CANCELLED || target == BookingStatus.EXPIRED) {
            short guests = (short) (entity.getAdults() + entity.getChildren());
            if (departures.releaseSeats(entity.getDeparture().getId(), guests) == 0)
                throw new ApplicationException("Could not release held seats");
            entity.setCancelledAt(target == BookingStatus.CANCELLED ? Instant.now() : null);
            entity.setCancelReason(command.reason());
        } else if (target == BookingStatus.CONFIRMED) {
            entity.setConfirmedAt(Instant.now()); entity.setConfirmedBy(command.actorUserId());
            entity.setHoldExpiresAt(Instant.now().plusSeconds(24 * 60 * 60));
        } else if (target == BookingStatus.PAID) entity.setPaidAt(Instant.now());
        entity.setStatus(target);
        entity = bookings.save(entity);
        saveLog(entity, previous, target, command.actorUserId());
        return toDomain(entity);
    }

    private void saveLog(BookingJpaEntity booking, BookingStatus from, BookingStatus to, Long actor) {
        BookingStatusLogJpaEntity log = new BookingStatusLogJpaEntity();
        log.setBooking(booking); log.setFromStatus(from); log.setToStatus(to); log.setCreatedBy(actor);
        logs.save(log);
    }

    private boolean allowed(BookingStatus from, BookingStatus to) {
        return switch (from) {
            case REQUESTED -> to == BookingStatus.CONFIRMED || to == BookingStatus.CANCELLED || to == BookingStatus.EXPIRED;
            case CONFIRMED -> to == BookingStatus.PAID || to == BookingStatus.CANCELLED || to == BookingStatus.EXPIRED;
            case PAID -> to == BookingStatus.TICKETED || to == BookingStatus.CANCELLED;
            default -> false;
        };
    }

    private Booking toDomain(BookingJpaEntity e) {
        return new Booking(e.getId(), e.getCode(), e.getDeparture().getId(), e.getTour().getId(), e.getCompanyId(), e.getUserId(),
                e.getContactName(), e.getContactPhone(), e.getContactEmail(), e.getAdults(), e.getChildren(), e.getAdultPrice(),
                e.getChildPrice(), e.getTotalAmount(), e.getStatus().name(), e.getHoldExpiresAt(), e.getCreatedAt(), e.getConfirmedAt(), e.getPaidAt());
    }
}
