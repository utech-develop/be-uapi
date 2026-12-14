package com.unou.application.port.out;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.domain.model.travel.TravelEvent;
import java.util.List;
import java.util.Optional;

public interface EventRepositoryPort {
    TravelEvent createDraft(CreateEventCommand command);
    List<TravelEvent> listByOwner(Long ownerUserId);
    List<TravelEvent> listByCompany(Long companyId);
    Optional<TravelEvent> findByCode(String code);
}
