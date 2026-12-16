package com.unou.infrastructure.persistence.adapter;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.out.OrganizationBillingPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.*;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.simple.JdbcClient;
import com.unou.domain.service.OrderPrice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.core.env.Environment;

@Component
@RequiredArgsConstructor
public class OrganizationBillingAdapter implements OrganizationBillingPort {
    private final JdbcClient db;
    private final Environment env;

    private record PaidOrder(long id, Long planId, String cycle, Integer smsQty) {}

    private void lockCompany(long companyId) {
        db.sql("select id from org_company where id=? and status='ACTIVE' for update")
                .param(companyId).query(Long.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp hoạt động"));
    }

    private void validateLimits(long companyId, Plan plan, Balance usage) {
        if ((plan.maxEmployees() != null && usage.employees() > plan.maxEmployees())
                || (plan.maxActiveEvents() != null && usage.activeEvents() > plan.maxActiveEvents())
                || (plan.maxParticipantsPerEvent() != null && db.sql("""
                    select exists(select 1 from trv_event t join trv_event_participant p on p.event_id=t.id
                        where t.company_id=? and t.status in ('DRAFT','UPCOMING','ONGOING')
                        group by t.id having count(*)>?)
                    """).params(companyId, plan.maxParticipantsPerEvent()).query(Boolean.class).single()))
            throw new ApplicationException("Đang sử dụng vượt hạn mức gói mới");
    }

    private int activate(long companyId, PaidOrder order) {
        var plan = db.sql("""
                select id,code,name,price_month,price_year,max_employees,max_active_events,
                       max_participants_per_event,sms_per_month from org_plan where id=?
                """).param(order.planId()).query(Plan.class).single();
        var usage = subscription(companyId);
        validateLimits(companyId, plan, usage);
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        LocalDate start = order.planId().equals(usage.planId()) ? usage.endDate().plusDays(1) : today;
        LocalDate end = "YEAR".equals(order.cycle()) ? start.plusYears(1) : start.plusMonths(1);
        db.sql("""
                update org_subscription set status='CANCELLED',updated_at=now()
                where company_id=? and status in ('TRIAL','ACTIVE','PAST_DUE')
                """).param(companyId).update();
        db.sql("""
                insert into org_subscription(company_id,plan_id,cycle,start_date,end_date,order_id,auto_renew)
                values (?,?,?,?,?,?,false)
                """).params(companyId, order.planId(), order.cycle(), today, end.minusDays(1), order.id()).update();
        return Math.multiplyExact(plan.smsPerMonth(), "YEAR".equals(order.cycle()) ? 12 : 1);
    }

    @Override
    public List<Plan> plans(int page, int size) {
        return db.sql("""
                select id,code,name,price_month,price_year,max_employees,max_active_events,
                       max_participants_per_event,sms_per_month from org_plan where is_public
                order by sort_order,id limit ? offset ?
                """).params(size, page * size).query(Plan.class).list();
    }

    @Override
    public Balance subscription(long companyId) {
        return db.sql("""
                select c.sms_balance,p.id plan_id,s.end_date,p.max_employees,p.max_active_events,p.max_participants_per_event,
                  (select count(*) from org_employee where company_id=c.id and status<>'LEFT') employees,
                  (select count(*) from trv_event where company_id=c.id and status in ('DRAFT','UPCOMING','ONGOING')) active_events
                from org_company c left join org_subscription s on c.id=s.company_id and s.status in ('TRIAL','ACTIVE')
                  and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                left join org_plan p on p.id=s.plan_id where c.id=?
                """).param(companyId).query(Balance.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    public Checkout order(long companyId, Purchase form) {
        lockCompany(companyId);
        String gateway = env.getProperty("VIETQR".equals(form.method()) ? "org.vietqr-url" : "org.card-url", "");
        if (!gateway.startsWith("https://")) throw new ApplicationException("Chưa cấu hình cổng thanh toán");
        boolean sms = form.smsQty() != null;
        long unit;
        if (sms) {
            unit = env.getProperty("org.sms-price", Long.class, 0L);
        } else {
            var plan = db.sql("""
                    select id,code,name,price_month,price_year,max_employees,max_active_events,
                           max_participants_per_event,sms_per_month from org_plan where id=? and is_public
                    """).param(form.planId()).query(Plan.class).optional()
                    .orElseThrow(() -> new ApplicationException("Gói không hợp lệ"));
            validateLimits(companyId, plan, subscription(companyId));
            unit = "YEAR".equals(form.cycle()) ? plan.priceYear() : plan.priceMonth();
        }
        if (unit < 0 || (sms && unit == 0)) throw new ApplicationException("Chưa cấu hình đơn giá");
        BigDecimal rate = env.getProperty("org.vat-rate", BigDecimal.class, BigDecimal.TEN);
        var price = OrderPrice.quote(unit, sms ? form.smsQty() : 1, rate);
        String code = "ORG-" + UUID.randomUUID().toString().replace("-", "").substring(0,16);
        long id = db.sql("""
                insert into org_order(company_id,code,kind,plan_id,cycle,sms_qty,amount,vat_rate,vat_amount,total_amount,expires_at)
                values (?,?,?,?,?,?,?,?,?,?,now()+interval '30 minutes') returning id
                """).params(companyId, code, sms ? "SMS_PACK" : "SUBSCRIPTION", form.planId(), form.cycle(),
                        form.smsQty(), price.amount(), rate, price.vat(), price.total()).query(Long.class).single();
        db.sql("insert into org_payment(company_id,order_id,method,amount) values (?,?,?,?)")
                .params(companyId, id, form.method(), price.total()).update();
        String url = gateway + (gateway.contains("?") ? "&" : "?") + "amount=" + price.total() + "&addInfo=" + code;
        return new Checkout(id, code, price.total(), form.method(), url);
    }

    @Override
    public List<Payment> payments(long companyId, int page, int size) {
        return db.sql("""
                select p.id,p.order_id,o.code,o.kind,p.method,p.amount,p.paid_at,o.expires_at,
                       case when p.status='PENDING' and o.expires_at<=now() then 'EXPIRED' else p.status end status
                from (select id from org_payment where company_id=? order by id desc limit ? offset ?) page
                join org_payment p on p.id=page.id
                join org_order o on o.id=p.order_id
                order by page.id desc
                """).params(companyId, size, page * size).query(Payment.class).list();
    }

    @Override
    public List<Invoice> invoices(long companyId, int page, int size) {
        return db.sql("""
                select i.id,i.order_id,i.invoice_series,i.invoice_no,i.buyer_name,i.buyer_tax_code,
                       i.amount,i.vat_amount,i.total_amount,i.status,i.file_url
                from (select id from org_invoice where company_id=? order by id desc limit ? offset ?) page
                join org_invoice i on i.id=page.id order by page.id desc
                """).params(companyId, size, page * size).query(Invoice.class).list();
    }

    @Override
    public Id settle(long companyId, long id, Settlement form) {
        lockCompany(companyId);
        if (db.sql("""
                select exists(select 1 from org_payment where company_id=? and order_id=? and amount=?
                               and provider_txn_id=? and status='SUCCESS')
                """).params(companyId, id, form.amount(), form.transactionId()).query(Boolean.class).single()) return new Id(id);
        var paid = db.sql("""
                update org_order set status='PAID',paid_at=now(),updated_at=now()
                where company_id=? and id=? and total_amount=? and status='PENDING' and expires_at>now()
                returning id,plan_id,cycle,sms_qty
                """).params(companyId, id, form.amount()).query(PaidOrder.class).optional()
                .orElseThrow(() -> new ApplicationException("Đơn hết hạn, sai số tiền hoặc đã xử lý"));
        if (db.sql("""
                update org_payment set status='SUCCESS',paid_at=now(),provider_txn_id=?,updated_at=now()
                where order_id=? and company_id=? and status='PENDING' and amount=?
                """).params(form.transactionId(), id, companyId, form.amount()).update() != 1)
            throw new ApplicationException("Không xác định được giao dịch");
        int grant = paid.smsQty() == null ? activate(companyId, paid) : paid.smsQty();
        if (grant > 0) {
            db.sql("""
                    with credit as (update org_company set sms_balance=sms_balance+? where id=? returning sms_balance)
                    insert into org_sms_ledger(company_id,change,reason,order_id,balance_after)
                    select ?,?,?,?,sms_balance from credit
                    """).params(grant, companyId, companyId, grant, paid.smsQty() == null ? "PLAN_GRANT" : "PURCHASE", id).update();
        }
        db.sql("""
                insert into org_invoice(company_id,order_id,buyer_name,buyer_tax_code,buyer_address,buyer_email,amount,vat_amount,total_amount)
                select c.id,o.id,coalesce(c.legal_name,c.name),c.tax_code,c.address,c.email,o.amount,o.vat_amount,o.total_amount
                from org_order o join org_company c on c.id=o.company_id where o.id=?
                """).param(id).update();
        return new Id(id);
    }

    @Override
    public Id issue(long companyId, long id, Issue form) {
        return db.sql("""
                update org_invoice set invoice_series=?,invoice_no=?,file_url=?,issued_at=now(),status='ISSUED'
                where id=? and company_id=? and status='DRAFT' returning id
                """).params(form.series(), form.number(), form.fileUrl(), id, companyId).query(Id.class).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy hóa đơn nháp"));
    }
}
