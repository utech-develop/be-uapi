package com.unou.application.usecase.travel;

import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.ListEventsUseCase;
import com.unou.application.port.out.EventRepositoryPort;
import com.unou.domain.model.travel.TravelEvent;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListEventsService implements ListEventsUseCase {
    private final EventRepositoryPort events;
    @Override public List<EventResult> byOwner(Long id) { if (id == null) throw new ApplicationException("ownerUserId is required"); return events.listByOwner(id).stream().map(TravelResultMapper::toResult).toList(); }
    @Override public List<EventResult> byCompany(Long id) { if (id == null) throw new ApplicationException("companyId is required"); return events.listByCompany(id).stream().map(TravelResultMapper::toResult).toList(); }
    @Override public EventResult byCode(String code) { return events.findByCode(code).map(TravelResultMapper::toResult).orElseThrow(() -> new ResourceNotFoundException("Event not found")); }
}
