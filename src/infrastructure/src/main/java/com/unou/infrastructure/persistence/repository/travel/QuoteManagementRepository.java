package com.unou.infrastructure.persistence.repository.travel;

import com.unou.application.dto.command.SaveQuoteRequestCommand;
import com.unou.application.dto.command.SendQuotationCommand;
import com.unou.application.dto.result.QuoteRequestResult;
import com.unou.application.dto.result.QuotationResult;
import com.unou.application.dto.result.TravelResults.EventResult;
import com.unou.application.exception.ApplicationException;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class QuoteManagementRepository {
    private final JdbcClient db;
    private static final String REQUEST_COLUMNS = "id,code,tour_id,company_id,contact_name,contact_phone,contact_email,group_name,need_vat,adults,children,desired_date,flex_days,pickup,budget_per_pax,note,status,created_at";

    @Transactional
    public QuoteRequestResult create(SaveQuoteRequestCommand c) {
        var tour = db.sql("select company_id,sale_mode,private_min_pax from trv_tour where id=:id and status='PUBLISHED'")
                .param("id", c.tourId()).query((rs, n) -> new Object[]{rs.getLong(1), rs.getString(2), rs.getObject(3, Short.class)}).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy tour hoặc tour chưa được phát hành."));
        String mode = (String) tour[1];
        Short min = (Short) tour[2];
        if ("JOIN".equals(mode)) throw new ApplicationException("Tour này không nhận yêu cầu tour riêng.");
        if (min != null && c.adults() + c.children() < min) throw new ApplicationException("Số khách chưa đạt mức tối thiểu của tour.");
        String code = "YC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return db.sql("""
                insert into trv_quote_request(code,tour_id,company_id,user_id,contact_name,contact_phone,contact_email,group_name,need_vat,adults,children,desired_date,flex_days,pickup,budget_per_pax,note,status)
                values (:code,:tourId,:companyId,:userId,:name,:phone,:email,:groupName,:vat,:adults,:children,:date,:flex,:pickup,:budget,:note,'NEW') returning
                """ + REQUEST_COLUMNS)
                .param("code", code).param("tourId", c.tourId()).param("companyId", tour[0]).param("userId", c.userId())
                .param("name", c.contactName().trim()).param("phone", c.contactPhone().trim()).param("email", c.contactEmail())
                .param("groupName", c.groupName()).param("vat", c.needVat()).param("adults", c.adults()).param("children", c.children())
                .param("date", c.desiredDate()).param("flex", c.flexDays()).param("pickup", c.pickup()).param("budget", c.budgetPerPax()).param("note", c.note())
                .query(QuoteRequestResult.class).single();
    }
    public List<QuoteRequestResult> list(Long companyId, Long tourId, String status) {
        StringBuilder sql = new StringBuilder("select ").append(REQUEST_COLUMNS).append(" from trv_quote_request where 1=1");
        var query = db.sql("select " + REQUEST_COLUMNS + " from trv_quote_request where 1=1");
        if (companyId != null) { sql.append(" and company_id=:companyId"); query = db.sql(sql.toString()).param("companyId", companyId); }
        if (tourId != null) { sql.append(" and tour_id=:tourId"); query = db.sql(sql.toString()); if (companyId != null) query = query.param("companyId", companyId); query = query.param("tourId", tourId); }
        if (status != null) { sql.append(" and status=:status"); query = db.sql(sql.toString()); if (companyId != null) query = query.param("companyId", companyId); if (tourId != null) query = query.param("tourId", tourId); query = query.param("status", status); }
        return query.query(QuoteRequestResult.class).list();
    }
    public QuoteRequestResult get(Long id) {
        return db.sql("select " + REQUEST_COLUMNS + " from trv_quote_request where id=?").param(id).query(QuoteRequestResult.class).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy yêu cầu báo giá."));
    }
    public List<QuotationResult> quotations(Long id) {
        if (db.sql("select id from trv_quote_request where id=?").param(id).query(Long.class).optional().isEmpty()) throw new ApplicationException("Không tìm thấy yêu cầu báo giá.");
        return db.sql("select id,quote_request_id as request_id,version_no,price_mode,adult_price,child_price,total_amount,deposit_percent,depart_date,valid_until,adjustments,status,sent_at,sent_by from trv_quotation where quote_request_id=? order by version_no")
                .param(id).query(QuotationResult.class).list();
    }
    @Transactional
    public QuotationResult send(SendQuotationCommand c) {
        String status = db.sql("select status from trv_quote_request where id=? for update").param(c.requestId()).query(String.class).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy yêu cầu báo giá."));
        if (!List.of("NEW", "QUOTED").contains(status)) throw new ApplicationException("Yêu cầu này không thể gửi báo giá mới.");
        short version = db.sql("select coalesce(max(version_no),0)+1 from trv_quotation where quote_request_id=?").param(c.requestId()).query(Integer.class).single().shortValue();
        db.sql("update trv_quotation set status='SUPERSEDED',updated_at=now() where quote_request_id=? and status='SENT'").param(c.requestId()).update();
        var result = db.sql("""
                insert into trv_quotation(quote_request_id,version_no,price_mode,adult_price,child_price,total_amount,deposit_percent,depart_date,valid_until,adjustments,status,sent_by,description,created_by,updated_by)
                values (:id,:version,:mode,:adult,:child,:total,:deposit,:depart,:valid,:adjustments,'SENT',:actor,:description,:actor,:actor)
                returning id,quote_request_id as request_id,version_no,price_mode,adult_price,child_price,total_amount,deposit_percent,depart_date,valid_until,adjustments,status,sent_at,sent_by
                """).param("id", c.requestId()).param("version", version).param("mode", c.priceMode()).param("adult", c.adultPrice()).param("child", c.childPrice())
                .param("total", c.totalAmount()).param("deposit", c.depositPercent()).param("depart", c.departDate()).param("valid", c.validUntil())
                .param("adjustments", c.adjustments()).param("actor", c.actorUserId()).param("description", c.description()).query(QuotationResult.class).single();
        db.sql("update trv_quote_request set status='QUOTED',updated_by=:actor,updated_at=now() where id=:id").param("actor", c.actorUserId()).param("id", c.requestId()).update();
        return result;
    }
    @Transactional
    public QuoteRequestResult changeStatus(Long id, String target, Long actor, String reason, Long depositAmount) {
        String current = db.sql("select status from trv_quote_request where id=? for update").param(id).query(String.class).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy yêu cầu báo giá."));
        boolean valid = switch (target) {
            case "ACCEPTED" -> current.equals("QUOTED");
            case "DEPOSITED" -> current.equals("ACCEPTED");
            case "DONE" -> current.equals("DEPOSITED");
            case "LOST" -> List.of("NEW", "QUOTED", "ACCEPTED").contains(current);
            default -> false;
        };
        if (!valid) throw new ApplicationException("Không thể chuyển trạng thái yêu cầu báo giá từ " + current + " sang " + target + ".");
        if (target.equals("ACCEPTED")) db.sql("update trv_quotation set status='ACCEPTED',updated_by=:actor,updated_at=now() where quote_request_id=:id and status='SENT'")
                .param("actor", actor).param("id", id).update();
        db.sql("update trv_quote_request set status=:status,accepted_at=case when :status='ACCEPTED' then now() else accepted_at end,deposit_at=case when :status='DEPOSITED' then now() else deposit_at end,deposit_amount=case when :status='DEPOSITED' then :depositAmount else deposit_amount end,done_at=case when :status='DONE' then now() else done_at end,lost_at=case when :status='LOST' then now() else lost_at end,lost_reason=case when :status='LOST' then :reason else lost_reason end,updated_by=:actor,updated_at=now() where id=:id")
                .param("status", target).param("reason", reason).param("depositAmount", depositAmount).param("actor", actor).param("id", id).update();
        return get(id);
    }

    @Transactional
    public EventResult createEvent(Long id, Long actor) {
        String status = db.sql("select status from trv_quote_request where id=? for update").param(id).query(String.class).optional()
                .orElseThrow(() -> new ApplicationException("Không tìm thấy yêu cầu báo giá."));
        if (!status.equals("DEPOSITED")) throw new ApplicationException("Chỉ tạo đoàn sau khi đã ghi nhận tiền cọc.");
        var event = db.sql("""
                insert into trv_event(company_id,owner_user_id,code,name,kind,start_at,end_at,meeting_point,contact_name,contact_phone,status,description,created_by,updated_by,quote_request_id)
                select qr.company_id,owner.user_id,'EVT-' || upper(substr(replace(gen_random_uuid()::text,'-',''),1,12)),
                       t.title || ' - ' || qr.code,'TOUR',q.depart_date::timestamptz,
                       q.depart_date::timestamptz + make_interval(days => t.duration_days::int),coalesce(qr.pickup,t.meeting_point),
                       qr.contact_name,qr.contact_phone,'DRAFT',coalesce(qr.note,''),:actor,:actor,qr.id
                from trv_quote_request qr join trv_tour t on t.id=qr.tour_id
                join trv_quotation q on q.quote_request_id=qr.id and q.status='ACCEPTED'
                join lateral (select user_id from org_employee where company_id=qr.company_id and company_role='OWNER' and status='ACTIVE' and user_id is not null order by id limit 1) owner on true
                where qr.id=:id
                returning id,company_id,owner_user_id,code,name,kind,departure_id,start_at,end_at,meeting_point,contact_name,contact_phone,status
                """).param("id", id).param("actor", actor).query(EventResult.class).optional()
                .orElseThrow(() -> new ApplicationException("Không thể tạo đoàn: thiếu báo giá được khách đồng ý hoặc chủ doanh nghiệp đang hoạt động."));
        db.sql("update trv_quote_request set status='DONE',done_at=now(),updated_by=:actor,updated_at=now() where id=:id")
                .param("actor", actor).param("id", id).update();
        return event;
    }
}
