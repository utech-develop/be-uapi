package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.infrastructure.persistence.adapter.OrganizationEvents;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.EventRepositoryPort;
import com.unou.domain.model.travel.TravelEvent;
import com.unou.infrastructure.persistence.entity.travel.EventJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.EventKind;
import com.unou.infrastructure.persistence.entity.travel.enums.EventStatus;
import com.unou.infrastructure.persistence.repository.travel.EventJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.TourDepartureJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EventPersistenceAdapter implements EventRepositoryPort {
    private final OrganizationEvents organization;
    private final EventJpaRepository events;
    private final TourDepartureJpaRepository departures;

    @Override @Transactional
    public TravelEvent createDraft(CreateEventCommand c) {
        organization.checkQuota(c.companyId(), null);
        EventJpaEntity e = new EventJpaEntity();
        e.setCompanyId(c.companyId()); e.setOwnerUserId(c.ownerUserId());
        e.setCode("EVT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        e.setName(c.name()); e.setKind(EventKind.valueOf(c.kind()));
        if (c.departureId() != null) e.setDeparture(departures.findById(c.departureId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour departure not found")));
        e.setStartAt(c.startAt()); e.setEndAt(c.endAt()); e.setMeetingPoint(c.meetingPoint());
        e.setContactName(c.contactName()); e.setContactPhone(c.contactPhone());
        e.setStatus(EventStatus.DRAFT); e.setDescription(c.description()); e.setCreatedBy(c.ownerUserId());
        e = events.save(e);
        return new TravelEvent(e.getId(), e.getCompanyId(), e.getOwnerUserId(), e.getCode(), e.getName(), e.getKind().name(),
                e.getDeparture() == null ? null : e.getDeparture().getId(), e.getStartAt(), e.getEndAt(), e.getMeetingPoint(),
                e.getContactName(), e.getContactPhone(), e.getStatus().name());
    }

    @Override @Transactional(readOnly = true)
    public List<TravelEvent> listByOwner(Long ownerUserId) {
        return events.findByOwnerUserIdOrderByStartAtAsc(ownerUserId).stream().map(this::toEvent).toList();
    }
    @Override @Transactional(readOnly = true)
    public List<TravelEvent> listByCompany(Long companyId) {
        return events.findByCompanyIdOrderByStartAtAsc(companyId).stream().map(this::toEvent).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<TravelEvent> findByCode(String code) { return events.findByCode(code).map(this::toEvent); }

    private TravelEvent toEvent(EventJpaEntity e) {
        return new TravelEvent(e.getId(), e.getCompanyId(), e.getOwnerUserId(), e.getCode(), e.getName(), e.getKind().name(),
                e.getDeparture() == null ? null : e.getDeparture().getId(), e.getStartAt(), e.getEndAt(), e.getMeetingPoint(),
                e.getContactName(), e.getContactPhone(), e.getStatus().name());
    }
}
