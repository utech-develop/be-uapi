package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.LeaveForm;
import com.unou.application.dto.command.OrganizationCommands.Review;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Leave;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class LeaveRequestRepository {
    private final JdbcClient db;

    public Id request(long companyId, long employeeId, LeaveForm form) {
        return db.sql("""
                insert into org_leave_request(company_id,employee_id,kind,from_at,to_at,reason)
                values (:cid,:eid,:kind,:fromAt,:toAt,:reason) returning id
                """)
                .param("kind", form.kind())
                .param("fromAt", form.fromAt())
                .param("toAt", form.toAt())
                .param("reason", form.reason()).param("cid", companyId).param("eid", employeeId).query(Id.class).single();
    }

    public List<Leave> requests(long companyId, int page, int size) {
        return db.sql("""
                select r.id,r.employee_id,r.kind,r.from_at,r.to_at,r.reason,r.status,r.approve_note
                from (select id from org_leave_request where company_id=? order by id desc limit ? offset ?) page
                join org_leave_request r on r.id=page.id order by page.id desc
                """).params(companyId, size, page * size).query(Leave.class).list();
    }

    public Optional<Leave> review(long companyId, long id, Review form, String status) {
        return db.sql("""
                update org_leave_request set status=?,approved_by=?,approved_at=now(),approve_note=?,updated_at=now()
                where company_id=? and id=? and status='PENDING'
                  and exists(select 1 from org_employee where id=? and company_id=? and status='ACTIVE')
                returning id,employee_id,kind,from_at,to_at,reason,status,approve_note
                """).params(status, form.approverId(), form.note(),
                        companyId, id, form.approverId(), companyId).query(Leave.class).optional();
    }
}
