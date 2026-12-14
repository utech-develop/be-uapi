package com.unou.application.port.in;

import com.unou.domain.model.travel.TravelEvent;
import java.util.List;

public interface ListEventsUseCase {
    List<TravelEvent> byOwner(Long ownerUserId);
    List<TravelEvent> byCompany(Long companyId);
    TravelEvent byCode(String code);
}
