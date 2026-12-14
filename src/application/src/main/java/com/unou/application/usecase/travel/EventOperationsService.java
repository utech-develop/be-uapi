package com.unou.application.usecase.travel;

import com.unou.application.dto.command.CreateEventStopCommand;
import com.unou.application.dto.command.RegisterParticipantCommand;
import com.unou.application.dto.command.CreateEventPhaseCommand;
import com.unou.application.dto.command.AddEventMemberCommand;
import com.unou.application.dto.command.MarkParticipantTicketSentCommand;
import com.unou.application.dto.result.EventStopResult;
import com.unou.application.dto.result.ParticipantResult;
import com.unou.application.dto.result.EventPhaseResult;
import com.unou.application.dto.result.EventMemberResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.EventOperationsUseCase;
import com.unou.application.port.out.EventOperationsPort;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class EventOperationsService implements EventOperationsUseCase {
    private final EventOperationsPort events;
    @Override public EventStopResult addStop(CreateEventStopCommand c) {
        if (c.name() == null || c.name().isBlank()) throw new ApplicationException("Stop name is required");
        if (c.startAt() != null && c.endAt() != null && c.endAt().isBefore(c.startAt())) throw new ApplicationException("Stop end must be after start");
        return events.addStop(c);
    }
    @Override public List<EventStopResult> listStops(Long eventId) { return events.listStops(eventId); }
    @Override public ParticipantResult register(RegisterParticipantCommand c) {
        if (c.fullName() == null || c.fullName().isBlank()) throw new ApplicationException("Participant name is required");
        if (c.gender() != null && !Set.of("MALE", "FEMALE", "OTHER").contains(c.gender())) throw new ApplicationException("Invalid gender");
        return events.register(c);
    }
    @Override public List<ParticipantResult> listParticipants(Long eventId) { return events.listParticipants(eventId); }
    @Override public EventPhaseResult addPhase(CreateEventPhaseCommand c) {
        if (c.name() == null || c.name().isBlank()) throw new ApplicationException("Phase name is required");
        if (c.startDate() != null && c.endDate() != null && c.endDate().isBefore(c.startDate())) throw new ApplicationException("Phase end must be on or after start");
        return events.addPhase(c);
    }
    @Override public List<EventPhaseResult> listPhases(Long eventId) { return events.listPhases(eventId); }
    @Override public EventMemberResult addMember(AddEventMemberCommand c) {
        if (c.userId() == null) throw new ApplicationException("Member user is required");
        return events.addMember(c);
    }
    @Override public List<EventMemberResult> listMembers(Long eventId) { return events.listMembers(eventId); }
    @Override public ParticipantResult markTicketSent(MarkParticipantTicketSentCommand c) { return events.markTicketSent(c); }
}
