package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.EventResult;
import java.util.List;

public interface ListEventsUseCase {
    List<EventResult> byOwner(Long ownerUserId);
    List<EventResult> byCompany(Long companyId);
    EventResult byCode(String code);
}
