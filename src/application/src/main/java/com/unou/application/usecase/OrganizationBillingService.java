package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.Issue;
import com.unou.application.dto.command.OrganizationCommands.Purchase;
import com.unou.application.dto.command.OrganizationCommands.Settlement;
import com.unou.application.dto.result.OrganizationResults.Balance;
import com.unou.application.dto.result.OrganizationResults.Checkout;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Invoice;
import com.unou.application.dto.result.OrganizationResults.PaidOrder;
import com.unou.application.dto.result.OrganizationResults.Payment;
import com.unou.application.dto.result.OrganizationResults.Plan;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.OrganizationBillingUseCase;
import com.unou.application.port.out.OrganizationBillingPort;
import com.unou.domain.service.OrderPrice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationBillingService implements OrganizationBillingUseCase {
    private final OrganizationBillingPort port;
    private final Settings settings;

    public record Settings(String vietQrUrl, String cardUrl, long smsPrice, BigDecimal vatRate) {}

    private void lockCompany(long companyId) {
        port.lockActiveCompany(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp hoạt động"));
    }

    private void validateLimits(long companyId, Plan plan, Balance usage) {
        if ((plan.maxEmployees() != null && usage.employees() > plan.maxEmployees())
                || (plan.maxActiveEvents() != null && usage.activeEvents() > plan.maxActiveEvents())
                || (plan.maxParticipantsPerEvent() != null && port.hasOversizedEvent(companyId, plan.maxParticipantsPerEvent())))
            throw new ApplicationException("Đang sử dụng vượt hạn mức gói mới");
    }

    private int activate(long companyId, PaidOrder order) {
        var plan = port.plan(order.planId()).orElseThrow(() -> new ApplicationException("Gói không hợp lệ"));
        var usage = subscription(companyId);
        validateLimits(companyId, plan, usage);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        LocalDate start = order.planId().equals(usage.planId()) ? usage.endDate().plusDays(1) : today;
        LocalDate end = "YEAR".equals(order.cycle()) ? start.plusYears(1) : start.plusMonths(1);
        port.cancelCurrent(companyId);
        port.activate(companyId, order, today, end.minusDays(1));
        return Math.multiplyExact(plan.smsPerMonth(), "YEAR".equals(order.cycle()) ? 12 : 1);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plan> plans(int page, int size) {
        return port.plans(page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Balance subscription(long companyId) {
        return port.subscription(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    @Transactional
    public Checkout order(long companyId, Purchase form) {
        if ((form.planId() == null) == (form.smsQty() == null) || (form.planId() == null) != (form.cycle() == null)) {
            throw new ApplicationException("Chọn gói kèm chu kỳ hoặc số SMS");
        }
        lockCompany(companyId);
        String gateway = "VIETQR".equals(form.method()) ? settings.vietQrUrl() : settings.cardUrl();
        if (!gateway.startsWith("https://")) throw new ApplicationException("Chưa cấu hình cổng thanh toán");
        boolean sms = form.smsQty() != null;
        long unit;
        if (sms) {
            unit = settings.smsPrice();
        } else {
            var plan = port.publicPlan(form.planId())
                    .orElseThrow(() -> new ApplicationException("Gói không hợp lệ"));
            validateLimits(companyId, plan, subscription(companyId));
            unit = "YEAR".equals(form.cycle()) ? plan.priceYear() : plan.priceMonth();
        }
        if (unit < 0 || (sms && unit == 0)) throw new ApplicationException("Chưa cấu hình đơn giá");
        BigDecimal rate = settings.vatRate();
        var price = OrderPrice.quote(unit, sms ? form.smsQty() : 1, rate);
        String code = "ORG-" + UUID.randomUUID().toString().replace("-", "").substring(0,16);
        long id = port.insertOrder(companyId, code, sms ? "SMS_PACK" : "SUBSCRIPTION", form, price, rate);
        port.insertPayment(companyId, id, form.method(), price.total());
        String url = gateway + (gateway.contains("?") ? "&" : "?") + "amount=" + price.total() + "&addInfo=" + code;
        return new Checkout(id, code, price.total(), form.method(), url);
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
        lockCompany(companyId);
        if (port.isSettled(companyId, id, form)) return new Id(id);
        var paid = port.markPaid(companyId, id, form)
                .orElseThrow(() -> new ApplicationException("Đơn hết hạn, sai số tiền hoặc đã xử lý"));
        if (port.settle(companyId, id, form) != 1)
            throw new ApplicationException("Không xác định được giao dịch");
        int grant = paid.smsQty() == null ? activate(companyId, paid) : paid.smsQty();
        if (grant > 0) {
            port.creditSms(companyId, id, grant, paid.smsQty() == null ? "PLAN_GRANT" : "PURCHASE");
        }
        port.createInvoice(id);
        return new Id(id);
    }

    @Override
    @Transactional
    public Id issue(long companyId, long id, Issue form) {
        return port.issue(companyId, id, form)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy hóa đơn nháp"));
    }
}
