package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.SaveQuoteRequestCommand;
import com.unou.application.dto.command.SendQuotationCommand;
import com.unou.application.dto.result.QuoteRequestResult;
import com.unou.application.dto.result.QuotationResult;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.port.in.QuoteManagementUseCase;
import com.unou.presentation.rest.request.travel.QuoteRequestBody;
import com.unou.presentation.rest.request.travel.SendQuotationBody;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class QuoteManagementController {
    private final QuoteManagementUseCase quotes;

    @PostMapping("/api/v1/tours/{tourId}/quote-requests")
    public QuoteRequestResult create(@PathVariable @Positive Long tourId, @Valid @RequestBody QuoteRequestBody r,
                                     HttpServletRequest http) {
        Long userId = (Long) http.getAttribute("authenticatedUserId");
        return quotes.create(new SaveQuoteRequestCommand(tourId, userId, r.contactName(), r.contactPhone(), r.contactEmail(), r.groupName(),
                r.needVat(), r.adults(), r.children() == null ? 0 : r.children(), r.desiredDate(), r.flexDays() == null ? 0 : r.flexDays(),
                r.pickup(), r.budgetPerPax(), r.note()));
    }

    @GetMapping("/api/v1/companies/{companyId}/quote-requests")
    public List<QuoteRequestResult> list(@PathVariable @Positive Long companyId, @RequestParam(required=false) Long tourId,
                                         @RequestParam(required=false) String status) {
        return quotes.list(companyId, tourId, status == null ? null : status.toUpperCase());
    }

    @GetMapping("/api/v1/quote-requests/{requestId}")
    public QuoteRequestResult get(@PathVariable @Positive Long requestId) { return quotes.get(requestId); }

    @GetMapping("/api/v1/quote-requests/{requestId}/quotations")
    public List<QuotationResult> quotations(@PathVariable @Positive Long requestId) { return quotes.quotations(requestId); }

    @PostMapping("/api/v1/quote-requests/{requestId}/quotations")
    public QuotationResult send(@PathVariable @Positive Long requestId, @Valid @RequestBody SendQuotationBody r) {
        return quotes.send(new SendQuotationCommand(requestId, r.priceMode().toUpperCase(), r.adultPrice(), r.childPrice(), r.totalAmount(),
                r.depositPercent(), r.departDate(), r.validUntil(), r.adjustments(), r.actorUserId(), r.description()));
    }

    @PostMapping("/api/v1/quote-requests/{requestId}/status")
    public QuoteRequestResult changeStatus(@PathVariable @Positive Long requestId, @RequestParam String status,
            @RequestParam Long actorUserId, @RequestParam(required=false) String reason,
            @RequestParam(required=false) Long depositAmount) {
        return quotes.changeStatus(requestId, status.toUpperCase(), actorUserId, reason, depositAmount);
    }

    @PostMapping("/api/v1/quote-requests/{requestId}/event")
    public EventResult createEvent(@PathVariable @Positive Long requestId, @RequestParam Long actorUserId) {
        return quotes.createEvent(requestId, actorUserId);
    }
}
