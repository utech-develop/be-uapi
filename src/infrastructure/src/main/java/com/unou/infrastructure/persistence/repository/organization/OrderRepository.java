package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Purchase;
import com.unou.application.dto.command.OrganizationCommands.Settlement;
import com.unou.application.dto.result.OrganizationResults.PaidOrder;
import com.unou.domain.service.OrderPrice;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderRepository {
    private final JdbcClient db;

    public long insertOrder(long companyId, String code, String kind, Purchase form, OrderPrice price, BigDecimal rate) {
        return db.sql("""
                insert into org_order(company_id,code,kind,plan_id,cycle,sms_qty,amount,vat_rate,vat_amount,total_amount,expires_at)
                values (?,?,?,?,?,?,?,?,?,?,now()+interval '30 minutes') returning id
                """).params(companyId, code, kind, form.planId(), form.cycle(),
                        form.smsQty(), price.amount(), rate, price.vat(), price.total()).query(Long.class).single();
    }

    public Optional<PaidOrder> markPaid(long companyId, long id, Settlement form) {
        return db.sql("""
                update org_order set status='PAID',paid_at=now(),updated_at=now()
                where company_id=? and id=? and total_amount=? and status='PENDING' and expires_at>now()
                returning id,plan_id,cycle,sms_qty
                """).params(companyId, id, form.amount()).query(PaidOrder.class).optional();
    }
}
