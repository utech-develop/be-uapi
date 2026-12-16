package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.AddEventMemberCommand;
import com.unou.application.dto.command.CreateEventPhaseCommand;
import com.unou.application.dto.command.CreateEventStopCommand;
import com.unou.application.dto.command.MarkParticipantTicketSentCommand;
import com.unou.application.dto.command.RegisterParticipantCommand;
import com.unou.application.dto.result.EventMemberResult;
import com.unou.application.dto.result.EventPhaseResult;
import com.unou.application.dto.result.EventStopResult;
import com.unou.application.dto.result.ParticipantResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.EventOperationsPort;
import com.unou.infrastructure.persistence.adapter.OrganizationEvents;
import com.unou.infrastructure.persistence.entity.travel.enums.Gender;
import com.unou.infrastructure.persistence.entity.travel.enums.TicketStatus;
import com.unou.infrastructure.persistence.entity.travel.EventMemberJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventParticipantJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventPhaseJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventStopJpaEntity;
import com.unou.infrastructure.persistence.repository.travel.EventJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventMemberJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventParticipantJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventPhaseJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventStopJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class EventOperationsPersistenceAdapter implements EventOperationsPort {
    private final OrganizationEvents organization;
    private final EventJpaRepository events;
    private final EventStopJpaRepository stops;
    private final EventParticipantJpaRepository participants;
    private final EventPhaseJpaRepository phases;
    private final EventMemberJpaRepository members;

    @Override @Transactional
    public EventStopResult addStop(CreateEventStopCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        EventStopJpaEntity stop = new EventStopJpaEntity();
        stop.setEvent(event); stop.setSortOrder(c.sortOrder()); stop.setName(c.name().trim()); stop.setAddress(c.address());
        stop.setLat(c.latitude()); stop.setLng(c.longitude()); stop.setGatherAt(c.gatherAt()); stop.setStartAt(c.startAt());
        stop.setEndAt(c.endAt()); stop.setRequiresCheckin(c.requiresCheckin()); stop.setDescription(c.description());
        stop.setCreatedBy(c.actorUserId()); stop.setUpdatedBy(c.actorUserId());
        return toStop(stops.save(stop));
    }

    @Override @Transactional(readOnly = true)
    public List<EventStopResult> listStops(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return stops.findByEvent_IdOrderBySortOrderAsc(eventId).stream().map(this::toStop).toList();
    }

    @Override @Transactional
    public ParticipantResult register(RegisterParticipantCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        organization.checkQuota(event.getCompanyId(), event.getId());
        EventParticipantJpaEntity p = new EventParticipantJpaEntity();
        p.setEvent(event); p.setFullName(c.fullName().trim()); p.setPhone(c.phone()); p.setEmail(c.email());
        p.setIdNumber(c.idNumber()); p.setBirthDate(c.birthDate());
        p.setGender(c.gender() == null ? null : Gender.valueOf(c.gender().toUpperCase()));
        p.setTicketCode("UNU-T-" + UUID.randomUUID().toString().replace("-", "").substring(0, 24).toUpperCase());
        p.setCreatedBy(c.actorUserId()); p.setUpdatedBy(c.actorUserId());
        return toParticipant(participants.save(p));
    }

    @Override @Transactional(readOnly = true)
    public List<ParticipantResult> listParticipants(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return participants.findByEvent_IdOrderByFullNameAsc(eventId).stream().map(this::toParticipant).toList();
    }

    @Override @Transactional
    public EventPhaseResult addPhase(CreateEventPhaseCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        EventPhaseJpaEntity p = new EventPhaseJpaEntity(); p.setEvent(event); p.setName(c.name().trim());
        p.setSortOrder(c.sortOrder()); p.setStartDate(c.startDate()); p.setEndDate(c.endDate());
        p.setDescription(c.description()); p.setCreatedBy(c.actorUserId()); p.setUpdatedBy(c.actorUserId());
        return toPhase(phases.save(p));
    }

    @Override @Transactional(readOnly = true)
    public List<EventPhaseResult> listPhases(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return phases.findByEvent_IdOrderBySortOrderAsc(eventId).stream().map(this::toPhase).toList();
    }

    @Override @Transactional
    public EventMemberResult addMember(AddEventMemberCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        organization.validateMember(event.getCompanyId(), c.userId(), c.employeeId(), c.roleId());
        if (members.existsByEvent_IdAndUserId(c.eventId(), c.userId())) throw new ApplicationException("User is already assigned to this event");
        EventMemberJpaEntity m = new EventMemberJpaEntity(); m.setEvent(event); m.setUserId(c.userId());
        m.setEmployeeId(c.employeeId()); m.setRoleId(c.roleId()); m.setCreatedBy(c.actorUserId()); m.setUpdatedBy(c.actorUserId());
        return toMember(members.save(m));
    }
    @Override @Transactional(readOnly = true)
    public List<EventMemberResult> listMembers(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return members.findByEvent_IdOrderByIdAsc(eventId).stream().map(this::toMember).toList();
    }

    @Override @Transactional
    public ParticipantResult markTicketSent(MarkParticipantTicketSentCommand c) {
        EventParticipantJpaEntity participant = participants.findByIdAndEvent_Id(c.participantId(), c.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found"));
        participant.setTicketStatus(TicketStatus.SENT); participant.setTicketSentAt(Instant.now()); participant.setUpdatedBy(c.actorUserId());
        return toParticipant(participants.save(participant));
    }

    private EventStopResult toStop(EventStopJpaEntity s) {
        return new EventStopResult(s.getId(), s.getEvent().getId(), s.getSortOrder(), s.getName(), s.getAddress(), s.getLat(), s.getLng(),
                s.getGatherAt(), s.getStartAt(), s.getEndAt(), Boolean.TRUE.equals(s.getRequiresCheckin()));
    }
    private ParticipantResult toParticipant(EventParticipantJpaEntity p) {
        return new ParticipantResult(p.getId(), p.getEvent().getId(), p.getFullName(), p.getPhone(), p.getEmail(), p.getIdNumber(),
                p.getBirthDate(), p.getGender() == null ? null : p.getGender().name(), p.getTicketCode(), p.getTicketStatus().name(), p.getTicketSentAt());
    }
    private EventPhaseResult toPhase(EventPhaseJpaEntity p) {
        return new EventPhaseResult(p.getId(), p.getEvent().getId(), p.getName(), p.getSortOrder(), p.getStartDate(), p.getEndDate());
    }
    private EventMemberResult toMember(EventMemberJpaEntity m) {
        return new EventMemberResult(m.getId(), m.getEvent().getId(), m.getUserId(), m.getEmployeeId(), m.getRoleId());
    }
}
