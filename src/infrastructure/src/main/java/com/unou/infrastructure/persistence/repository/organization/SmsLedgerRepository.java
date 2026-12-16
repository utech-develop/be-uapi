package com.unou.infrastructure.persistence.repository.organization;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SmsLedgerRepository {
    private final JdbcClient db;

    public void creditSms(long companyId, long id, int grant, String reason) {
        db.sql("""
                with credit as (update org_company set sms_balance=sms_balance+? where id=? returning sms_balance)
                insert into org_sms_ledger(company_id,change,reason,order_id,balance_after)
                select ?,?,?,?,sms_balance from credit
                """).params(grant, companyId, companyId, grant, reason, id).update();
    }
}
