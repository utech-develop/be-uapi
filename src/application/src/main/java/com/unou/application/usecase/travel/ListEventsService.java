package com.unou.application.usecase.travel;

import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.ListEventsUseCase;
import com.unou.application.port.out.EventRepositoryPort;
import com.unou.domain.model.travel.TravelEvent;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListEventsService implements ListEventsUseCase {
    private final EventRepositoryPort events;
    @Override public List<TravelEvent> byOwner(Long id) { if (id == null) throw new ApplicationException("ownerUserId is required"); return events.listByOwner(id); }
    @Override public List<TravelEvent> byCompany(Long id) { if (id == null) throw new ApplicationException("companyId is required"); return events.listByCompany(id); }
    @Override public TravelEvent byCode(String code) { return events.findByCode(code).orElseThrow(() -> new ResourceNotFoundException("Event not found")); }
}
