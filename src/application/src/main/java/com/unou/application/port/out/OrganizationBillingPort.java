package com.unou.application.port.out;

import com.unou.application.dto.command.OrganizationCommands.Issue;
import com.unou.application.dto.command.OrganizationCommands.Purchase;
import com.unou.application.dto.command.OrganizationCommands.Settlement;
import com.unou.application.dto.result.OrganizationResults.Balance;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invoice;
import com.unou.application.dto.result.OrganizationResults.PaidOrder;
import com.unou.application.dto.result.OrganizationResults.Payment;
import com.unou.application.dto.result.OrganizationResults.Plan;
import com.unou.domain.service.OrderPrice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrganizationBillingPort {
    Optional<Long> lockActiveCompany(long companyId);

    boolean hasOversizedEvent(long companyId, int limit);

    Optional<Plan> plan(long planId);

    Optional<Plan> publicPlan(long planId);

    List<Plan> plans(int page, int size);

    void cancelCurrent(long companyId);

    void activate(long companyId, PaidOrder order, LocalDate today, LocalDate endDate);

    Optional<Balance> subscription(long companyId);

    long insertOrder(long companyId, String code, String kind, Purchase form, OrderPrice price, BigDecimal rate);

    void insertPayment(long companyId, long id, String method, long amount);

    List<Payment> payments(long companyId, int page, int size);

    List<Invoice> invoices(long companyId, int page, int size);

    boolean isSettled(long companyId, long id, Settlement form);

    Optional<PaidOrder> markPaid(long companyId, long id, Settlement form);

    int settle(long companyId, long id, Settlement form);

    void creditSms(long companyId, long id, int grant, String reason);

    void createInvoice(long id);

    Optional<Id> issue(long companyId, long id, Issue form);
}
