package com.unou.application.port.in;

import com.unou.application.dto.command.CreateEventStopCommand;
import com.unou.application.dto.command.RegisterParticipantCommand;
import com.unou.application.dto.command.CreateEventPhaseCommand;
import com.unou.application.dto.command.AddEventMemberCommand;
import com.unou.application.dto.command.MarkParticipantTicketSentCommand;
import com.unou.application.dto.result.EventStopResult;
import com.unou.application.dto.result.ParticipantResult;
import com.unou.application.dto.result.EventPhaseResult;
import com.unou.application.dto.result.EventMemberResult;
import java.util.List;

public interface EventOperationsUseCase {
    EventStopResult addStop(CreateEventStopCommand command);
    List<EventStopResult> listStops(Long eventId);
    ParticipantResult register(RegisterParticipantCommand command);
    List<ParticipantResult> listParticipants(Long eventId);
    EventPhaseResult addPhase(CreateEventPhaseCommand command);
    List<EventPhaseResult> listPhases(Long eventId);
    EventMemberResult addMember(AddEventMemberCommand command);
    List<EventMemberResult> listMembers(Long eventId);
    ParticipantResult markTicketSent(MarkParticipantTicketSentCommand command);
}
