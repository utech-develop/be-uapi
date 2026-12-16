package com.unou.application.port.in;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;

public interface OrganizationBillingUseCase {
    List<Plan> plans(int page, int size);

    Balance subscription(long companyId);

    Checkout order(long companyId, Purchase form);

    List<Payment> payments(long companyId, int page, int size);

    List<Invoice> invoices(long companyId, int page, int size);

    Id settle(long companyId, long id, Settlement form);

    Id issue(long companyId, long id, Issue form);
}
