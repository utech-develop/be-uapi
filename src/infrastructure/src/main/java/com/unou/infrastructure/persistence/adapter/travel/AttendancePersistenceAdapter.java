package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.infrastructure.persistence.adapter.OrganizationEvents;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.AttendancePort;
import com.unou.domain.model.travel.AttendanceRecord;
import com.unou.infrastructure.persistence.entity.travel.EventAttendanceJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventParticipantJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.AttendanceStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.CheckinMethod;
import com.unou.infrastructure.persistence.repository.travel.EventAttendanceJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventParticipantJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventStopJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AttendancePersistenceAdapter implements AttendancePort {
    private final OrganizationEvents organization;
    private final EventAttendanceJpaRepository attendance;
    private final EventParticipantJpaRepository participants;
    private final EventStopJpaRepository stops;

    @Override @Transactional
    public AttendanceRecord mark(MarkAttendanceCommand command) {
        var stop = stops.findByIdAndEvent_Id(command.stopId(), command.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event stop not found"));
        EventParticipantJpaEntity participant = "QR".equals(command.method())
                ? participants.findByTicketCodeAndEvent_Id(command.ticketCode(), command.eventId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket not found for this event"))
                : participants.findByIdAndEvent_Id(command.participantId(), command.eventId())
                    .orElseThrow(() -> new ResourceNotFoundException("Participant not found for this event"));
        if (!Boolean.TRUE.equals(stop.getRequiresCheckin())) throw new ApplicationException("Check-in is disabled for this stop");
        EventAttendanceJpaEntity entity = attendance.findByStop_IdAndParticipant_Id(stop.getId(), participant.getId())
                .orElseGet(EventAttendanceJpaEntity::new);
        Long previousUser = entity.getCheckedBy();
        Instant previousTime = entity.getCheckedAt();
        entity.setEvent(stop.getEvent()); entity.setStop(stop); entity.setParticipant(participant);
        entity.setStatus(AttendanceStatus.valueOf(command.status())); entity.setMethod(CheckinMethod.valueOf(command.method()));
        entity.setCheckedAt(Instant.now()); entity.setCheckedBy(command.checkedBy());
        if (entity.getId() == null) entity.setCreatedBy(command.checkedBy());
        entity.setUpdatedBy(command.checkedBy());
        entity = attendance.saveAndFlush(entity);
        organization.recalculateTour(command.eventId(), previousUser, previousTime);
        if (entity.getStatus() == AttendanceStatus.PRESENT || entity.getStatus() == AttendanceStatus.LATE) {
            organization.creditTour(entity.getId());
        }
        return new AttendanceRecord(entity.getId(), stop.getEvent().getId(), stop.getId(), participant.getId(),
                participant.getFullName(), participant.getPhone(), entity.getStatus().name(), entity.getMethod().name(),
                entity.getCheckedAt(), entity.getCheckedBy());
    }

    @Override @Transactional(readOnly = true)
    public List<AttendanceRecord> list(Long eventId, Long stopId) {
        var stop = stops.findByIdAndEvent_Id(stopId, eventId).orElseThrow(() -> new ResourceNotFoundException("Event stop not found"));
        var rows = attendance.findByEvent_IdAndStop_Id(eventId, stopId).stream()
                .collect(Collectors.toMap(a -> a.getParticipant().getId(), Function.identity()));
        return participants.findByEvent_IdOrderByFullNameAsc(eventId).stream().map(p -> {
            var checked = rows.get(p.getId());
            return new AttendanceRecord(checked == null ? null : checked.getId(), eventId, stop.getId(), p.getId(), p.getFullName(),
                    p.getPhone(), checked == null ? "NOT_CHECKED" : checked.getStatus().name(),
                    checked == null ? null : checked.getMethod().name(), checked == null ? null : checked.getCheckedAt(),
                    checked == null ? null : checked.getCheckedBy());
        }).toList();
    }
}
