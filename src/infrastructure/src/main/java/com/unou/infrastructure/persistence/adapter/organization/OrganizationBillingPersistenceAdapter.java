package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.dto.command.OrganizationCommands.Issue;
import com.unou.application.dto.command.OrganizationCommands.Purchase;
import com.unou.application.dto.command.OrganizationCommands.Settlement;
import com.unou.application.dto.result.OrganizationResults.Balance;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invoice;
import com.unou.application.dto.result.OrganizationResults.PaidOrder;
import com.unou.application.dto.result.OrganizationResults.Payment;
import com.unou.application.dto.result.OrganizationResults.Plan;
import com.unou.application.port.out.OrganizationBillingPort;
import com.unou.domain.service.OrderPrice;
import com.unou.infrastructure.persistence.repository.organization.CompanyProfileRepository;
import com.unou.infrastructure.persistence.repository.organization.InvoiceRepository;
import com.unou.infrastructure.persistence.repository.organization.OrderRepository;
import com.unou.infrastructure.persistence.repository.organization.PaymentRepository;
import com.unou.infrastructure.persistence.repository.organization.PlanJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.SmsLedgerRepository;
import com.unou.infrastructure.persistence.repository.organization.SubscriptionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationBillingPersistenceAdapter implements OrganizationBillingPort {
    private final CompanyProfileRepository companyProfileRepo;
    private final SubscriptionRepository subscriptionRepo;
    private final PlanJpaRepository planJpaRepo;
    private final OrderRepository orderRepo;
    private final PaymentRepository paymentRepo;
    private final InvoiceRepository invoiceRepo;
    private final SmsLedgerRepository smsLedgerRepo;

    @Override
    public Optional<Long> lockActiveCompany(long companyId) {
        return companyProfileRepo.lockActiveCompany(companyId);
    }

    @Override
    public boolean hasOversizedEvent(long companyId, int limit) {
        return subscriptionRepo.hasOversizedEvent(companyId, limit);
    }

    @Override
    public Optional<Plan> plan(long planId) {
        return planJpaRepo.findPlanById(planId);
    }

    @Override
    public Optional<Plan> publicPlan(long planId) {
        return planJpaRepo.findByIdAndIsPublicTrue(planId);
    }

    @Override
    public List<Plan> plans(int page, int size) {
        return planJpaRepo.findByIsPublicTrueOrderBySortOrderAscIdAsc(PageRequest.of(page, size));
    }

    @Override
    public void cancelCurrent(long companyId) {
        subscriptionRepo.cancelCurrent(companyId);
    }

    @Override
    public void activate(long companyId, PaidOrder order, LocalDate today, LocalDate endDate) {
        subscriptionRepo.activate(companyId, order, today, endDate);
    }

    @Override
    public Optional<Balance> subscription(long companyId) {
        return subscriptionRepo.subscription(companyId);
    }

    @Override
    public long insertOrder(long companyId, String code, String kind, Purchase form, OrderPrice price, BigDecimal rate) {
        return orderRepo.insertOrder(companyId, code, kind, form, price, rate);
    }

    @Override
    public void insertPayment(long companyId, long id, String method, long amount) {
        paymentRepo.insertPayment(companyId, id, method, amount);
    }

    @Override
    public List<Payment> payments(long companyId, int page, int size) {
        return paymentRepo.payments(companyId, page, size);
    }

    @Override
    public List<Invoice> invoices(long companyId, int page, int size) {
        return invoiceRepo.invoices(companyId, page, size);
    }

    @Override
    public boolean isSettled(long companyId, long id, Settlement form) {
        return paymentRepo.isSettled(companyId, id, form);
    }

    @Override
    public Optional<PaidOrder> markPaid(long companyId, long id, Settlement form) {
        return orderRepo.markPaid(companyId, id, form);
    }

    @Override
    public int settle(long companyId, long id, Settlement form) {
        return paymentRepo.settle(companyId, id, form);
    }

    @Override
    public void creditSms(long companyId, long id, int grant, String reason) {
        smsLedgerRepo.creditSms(companyId, id, grant, reason);
    }

    @Override
    public void createInvoice(long id) {
        invoiceRepo.createInvoice(id);
    }

    @Override
    public Optional<Id> issue(long companyId, long id, Issue form) {
        return invoiceRepo.issue(companyId, id, form);
    }
}
