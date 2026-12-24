package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.SaveQuoteRequestCommand;
import com.unou.application.dto.command.SendQuotationCommand;
import com.unou.application.dto.result.QuoteRequestResult;
import com.unou.application.dto.result.QuotationResult;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.port.out.QuoteManagementPort;
import com.unou.infrastructure.persistence.repository.travel.QuoteManagementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class QuoteManagementPersistenceAdapter implements QuoteManagementPort {
    private final QuoteManagementRepository quotes;
    @Override public QuoteRequestResult create(SaveQuoteRequestCommand c) { return quotes.create(c); }
    @Override public List<QuoteRequestResult> list(Long companyId, Long tourId, String status) { return quotes.list(companyId, tourId, status); }
    @Override public QuoteRequestResult get(Long id) { return quotes.get(id); }
    @Override public List<QuotationResult> quotations(Long id) { return quotes.quotations(id); }
    @Override public QuotationResult send(SendQuotationCommand c) { return quotes.send(c); }
    @Override public QuoteRequestResult changeStatus(Long id, String status, Long actor, String reason, Long depositAmount) { return quotes.changeStatus(id, status, actor, reason, depositAmount); }
    @Override public EventResult createEvent(Long id, Long actor) { return quotes.createEvent(id, actor); }
}
