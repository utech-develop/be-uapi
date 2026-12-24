package com.unou.application.port.in;

import com.unou.application.dto.command.SaveQuoteRequestCommand;
import com.unou.application.dto.command.SendQuotationCommand;
import com.unou.application.dto.result.QuoteRequestResult;
import com.unou.application.dto.result.QuotationResult;
import com.unou.application.dto.result.TravelResults.EventResult;
import java.util.List;

public interface QuoteManagementUseCase {
    QuoteRequestResult create(SaveQuoteRequestCommand command);
    List<QuoteRequestResult> list(Long companyId, Long tourId, String status);
    QuoteRequestResult get(Long requestId);
    List<QuotationResult> quotations(Long requestId);
    QuotationResult send(SendQuotationCommand command);
    QuoteRequestResult changeStatus(Long requestId, String status, Long actorUserId, String reason, Long depositAmount);
    EventResult createEvent(Long requestId, Long actorUserId);
}
