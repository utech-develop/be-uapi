package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.result.OrganizationResults.Balance;
import com.unou.application.dto.result.OrganizationResults.PaidOrder;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SubscriptionRepository {
    private final JdbcClient db;

    public boolean exceedsStaffLimit(long companyId) {
        return db.sql("""
                select exists(select 1 from org_subscription s join org_plan p on p.id=s.plan_id
                  where s.company_id=? and s.status in ('ACTIVE','TRIAL')
                  and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                  and p.max_employees < (select count(*) from org_employee where company_id=? and status <> 'LEFT'))
                """).params(companyId, companyId).query(Boolean.class).single();
    }

    public boolean hasOversizedEvent(long companyId, int limit) {
        return db.sql("""
                select exists(select 1 from trv_event t join trv_event_participant p on p.event_id=t.id
                    where t.company_id=? and t.status in ('DRAFT','UPCOMING','ONGOING')
                    group by t.id having count(*)>?)
                """).params(companyId, limit).query(Boolean.class).single();
    }

    public void cancelCurrent(long companyId) {
        db.sql("""
                update org_subscription set status='CANCELLED',updated_at=now()
                where company_id=? and status in ('TRIAL','ACTIVE','PAST_DUE')
                """).param(companyId).update();
    }

    public void activate(long companyId, PaidOrder order, LocalDate today, LocalDate endDate) {
        db.sql("""
                insert into org_subscription(company_id,plan_id,cycle,start_date,end_date,order_id,auto_renew)
                values (?,?,?,?,?,?,false)
                """).params(companyId, order.planId(), order.cycle(), today, endDate, order.id()).update();
    }

    public Optional<Balance> subscription(long companyId) {
        return db.sql("""
                select c.sms_balance,p.id plan_id,s.end_date,p.max_employees,p.max_active_events,p.max_participants_per_event,
                  (select count(*) from org_employee where company_id=c.id and status<>'LEFT') employees,
                  (select count(*) from trv_event where company_id=c.id and status in ('DRAFT','UPCOMING','ONGOING')) active_events
                from org_company c left join org_subscription s on c.id=s.company_id and s.status in ('TRIAL','ACTIVE')
                  and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                left join org_plan p on p.id=s.plan_id where c.id=?
                """).param(companyId).query(Balance.class).optional();
    }

    public boolean quotaReached(long companyId, Long eventId) {
        return db.sql("""
                select exists(select 1 from org_subscription s join org_plan p on p.id=s.plan_id
                   where s.company_id=? and s.status in ('TRIAL','ACTIVE')
                   and (now() at time zone 'Asia/Ho_Chi_Minh')::date between s.start_date and s.end_date
                   and case when ?::bigint is null then p.max_active_events <=
                       (select count(*) from trv_event where company_id=? and status in ('DRAFT','UPCOMING','ONGOING'))
                     else p.max_participants_per_event <=
                       (select count(*) from trv_event_participant where event_id=?) end)
                """).params(companyId, eventId, companyId, eventId).query(Boolean.class).single();
    }
}
