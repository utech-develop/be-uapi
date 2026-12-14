package com.unou.application.usecase.travel;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.CreateEventUseCase;
import com.unou.application.port.out.EventRepositoryPort;
import com.unou.domain.model.travel.TravelEvent;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class CreateEventService implements CreateEventUseCase {
    private static final Set<String> KINDS = Set.of("TOUR", "EVENT", "OTHER");
    private final EventRepositoryPort events;
    @Override public EventResult execute(CreateEventCommand c) {
        if (c.ownerUserId() == null || c.name() == null || c.name().isBlank() || c.startAt() == null || c.endAt() == null)
            throw new ApplicationException("Owner, name and event dates are required");
        if (c.endAt().isBefore(c.startAt())) throw new ApplicationException("Event end must be after start");
        String kind = c.kind() == null ? "TOUR" : c.kind().toUpperCase();
        if (!KINDS.contains(kind)) throw new ApplicationException("Invalid event kind");
        return TravelResultMapper.toResult(events.createDraft(new CreateEventCommand(c.companyId(), c.ownerUserId(), c.name().trim(), kind,
                c.departureId(), c.startAt(), c.endAt(), c.meetingPoint(), c.contactName(), c.contactPhone(), c.description())));
    }
}
