package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Settlement;
import com.unou.application.dto.result.OrganizationResults.Payment;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PaymentRepository {
    private final JdbcClient db;

    public void insertPayment(long companyId, long id, String method, long amount) {
        db.sql("insert into org_payment(company_id,order_id,method,amount) values (?,?,?,?)")
                .params(companyId, id, method, amount).update();
    }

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

    public boolean isSettled(long companyId, long id, Settlement form) {
        return db.sql("""
                select exists(select 1 from org_payment where company_id=? and order_id=? and amount=?
                               and provider_txn_id=? and status='SUCCESS')
                """).params(companyId, id, form.amount(), form.transactionId()).query(Boolean.class).single();
    }

    public int settle(long companyId, long id, Settlement form) {
        return db.sql("""
                update org_payment set status='SUCCESS',paid_at=now(),provider_txn_id=?,updated_at=now()
                where order_id=? and company_id=? and status='PENDING' and amount=?
                """).params(form.transactionId(), id, companyId, form.amount()).update();
    }
}
