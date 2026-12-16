package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.in.OrganizationBillingUseCase;
import com.unou.application.port.out.OrganizationBillingPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.ApplicationException;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationBillingService implements OrganizationBillingUseCase {
    private final OrganizationBillingPort port;

    @Override
    @Transactional(readOnly = true)
    public List<Plan> plans(int page, int size) {
        return port.plans(page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Balance subscription(long companyId) {
        return port.subscription(companyId);
    }

    @Override
    @Transactional
    public Checkout order(long companyId, Purchase form) {
        if ((form.planId() == null) == (form.smsQty() == null) || (form.planId() == null) != (form.cycle() == null)) {
            throw new ApplicationException("Chọn gói kèm chu kỳ hoặc số SMS");
        }
        return port.order(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> payments(long companyId, int page, int size) {
        return port.payments(companyId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invoice> invoices(long companyId, int page, int size) {
        return port.invoices(companyId, page, size);
    }

    @Override
    @Transactional
    public Id settle(long companyId, long id, Settlement form) {
        return port.settle(companyId, id, form);
    }

    @Override
    @Transactional
    public Id issue(long companyId, long id, Issue form) {
        return port.issue(companyId, id, form);
    }
}
