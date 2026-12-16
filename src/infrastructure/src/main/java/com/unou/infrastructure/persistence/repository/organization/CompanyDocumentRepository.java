package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Decision;
import com.unou.application.dto.command.OrganizationCommands.DocumentForm;
import com.unou.application.dto.result.OrganizationResults.Id;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CompanyDocumentRepository {
    private final JdbcClient db;

    public Id insertDocument(long companyId, DocumentForm form) {
        return db.sql("""
                insert into org_company_document(company_id,kind,file_url,expiry_date,created_by)
                values (:cid,:kind,:fileUrl,:expiryDate,:actorUserId) returning id
                """)
                .param("kind", form.kind())
                .param("fileUrl", form.fileUrl())
                .param("expiryDate", form.expiryDate())
                .param("actorUserId", form.actorUserId()).param("cid", companyId).query(Id.class).single();
    }

    public int reviewDocuments(long companyId, Decision form, String status) {
        return db.sql("""
                update org_company_document set status=?,reviewed_by=?,reviewed_at=now(),review_note=?
                where company_id=? and status='PENDING'
                """).params(status, form.actorUserId(), form.note(), companyId).update();
    }

    public boolean hasExpiredDocuments(long companyId) {
        return db.sql("""
                select exists(select 1 from org_company_document where company_id=? and status='PENDING'
                              and expiry_date <= current_date)
                """).param(companyId).query(Boolean.class).single();
    }
}
