package com.unou.application.usecase.travel;

import com.unou.application.dto.command.SaveQuoteRequestCommand;
import com.unou.application.dto.command.SendQuotationCommand;
import com.unou.application.dto.result.QuoteRequestResult;
import com.unou.application.dto.result.QuotationResult;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.QuoteManagementUseCase;
import com.unou.application.port.out.QuoteManagementPort;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class QuoteManagementService implements QuoteManagementUseCase {
    private final QuoteManagementPort quotes;
    @Override public QuoteRequestResult create(SaveQuoteRequestCommand c) {
        if (c.tourId() == null || blank(c.contactName()) || blank(c.contactPhone()) || c.adults() < 1
                || c.children() < 0 || c.desiredDate() == null || c.flexDays() < 0 || c.flexDays() > 30
                || (c.budgetPerPax() != null && c.budgetPerPax() < 0)) throw new ApplicationException("Thông tin yêu cầu báo giá không hợp lệ.");
        return quotes.create(c);
    }
    @Override public List<QuoteRequestResult> list(Long companyId, Long tourId, String status) { return quotes.list(companyId, tourId, status); }
    @Override public QuoteRequestResult get(Long requestId) { return quotes.get(requestId); }
    @Override public List<QuotationResult> quotations(Long requestId) { return quotes.quotations(requestId); }
    @Override public QuotationResult send(SendQuotationCommand c) {
        if (c.requestId() == null || c.departDate() == null || c.validUntil() == null || c.validUntil().isAfter(c.departDate())
                || c.depositPercent() < 0 || c.depositPercent() > 100 || c.totalAmount() == null || c.totalAmount() < 0
                || !Set.of("PER_PAX", "TOTAL").contains(c.priceMode()) || ("PER_PAX".equals(c.priceMode()) && c.adultPrice() == null))
            throw new ApplicationException("Thông tin báo giá không hợp lệ.");
        return quotes.send(c);
    }
    @Override public QuoteRequestResult changeStatus(Long id, String status, Long actor, String reason, Long depositAmount) {
        if (!Set.of("ACCEPTED", "DEPOSITED", "DONE", "LOST").contains(status)) throw new ApplicationException("Trạng thái yêu cầu báo giá không hợp lệ.");
        if ("LOST".equals(status) && blank(reason)) throw new ApplicationException("Cần nhập lý do không thành.");
        if ("DEPOSITED".equals(status) && (depositAmount == null || depositAmount < 0)) throw new ApplicationException("Nhập số tiền cọc đã nhận.");
        return quotes.changeStatus(id, status, actor, reason, depositAmount);
    }
    @Override public EventResult createEvent(Long requestId, Long actorUserId) { return quotes.createEvent(requestId, actorUserId); }
    private boolean blank(String s) { return s == null || s.isBlank(); }
}
