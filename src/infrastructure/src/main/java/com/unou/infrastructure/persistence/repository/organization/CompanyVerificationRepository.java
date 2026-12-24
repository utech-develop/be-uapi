package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.CompanyVerificationCommand;
import com.unou.application.dto.result.CompanyVerificationResult;
import com.unou.application.dto.result.CompanyVerificationDocumentResult;
import com.unou.application.dto.command.CompanyVerificationDocumentCommand;
import com.unou.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class CompanyVerificationRepository {
    private final JdbcClient db;

    @Transactional
    public CompanyVerificationResult saveDraft(CompanyVerificationCommand c) {
        var updated = db.sql("""
                update org_company_verification set current_step=:step, snapshot=cast(:snapshot as jsonb), updated_at=now()
                where company_id=:companyId and status='DRAFT'
                returning id,company_id,round_no,status,current_step,snapshot::text as snapshot_json
                """).param("step", c.currentStep()).param("snapshot", c.snapshotJson()).param("companyId", c.companyId())
                .query(CompanyVerificationResult.class).optional();
        if (updated.isPresent()) return updated.get();
        if (db.sql("select id from org_company_verification where company_id=? and status='SUBMITTED'")
                .param(c.companyId()).query(Long.class).optional().isPresent())
            throw new DomainException("Há»“ sÆ¡ Ä‘ang chá» duyá»‡t, chÆ°a thá»ƒ chá»‰nh sá»­a.");
        if (db.sql("select id from org_company where id=?").param(c.companyId()).query(Long.class).optional().isEmpty())
            throw new DomainException("KhÃ´ng tÃ¬m tháº¥y doanh nghiá»‡p.");
        return db.sql("""
                insert into org_company_verification(company_id,round_no,status,current_step,snapshot)
                values (:companyId,(select coalesce(max(round_no),0)+1 from org_company_verification where company_id=:companyId),'DRAFT',:step,cast(:snapshot as jsonb))
                returning id,company_id,round_no,status,current_step,snapshot::text as snapshot_json
                """).param("companyId", c.companyId()).param("step", c.currentStep()).param("snapshot", c.snapshotJson())
                .query(CompanyVerificationResult.class).single();
    }

    @Transactional
    public CompanyVerificationResult submit(CompanyVerificationCommand c, List<CompanyVerificationDocumentCommand> documents) {
        var saved = db.sql("""
                update org_company_verification set status='SUBMITTED',current_step=5,snapshot=cast(:snapshot as jsonb),
                  submitted_at=now(),updated_at=now()
                where company_id=:companyId and status='DRAFT'
                returning id,company_id,round_no,status,current_step,snapshot::text as snapshot_json
                """).param("snapshot", c.snapshotJson()).param("companyId", c.companyId())
                .query(CompanyVerificationResult.class).optional()
                .orElseThrow(() -> new DomainException("KhÃ´ng cÃ³ há»“ sÆ¡ nhÃ¡p Ä‘á»ƒ gá»­i xÃ¡c minh."));
        String companyType = db.sql("select coalesce(company_type,'') from org_company where id=?").param(c.companyId()).query(String.class).optional()
                .orElseThrow(() -> new DomainException("KhÃ´ng tÃ¬m tháº¥y doanh nghiá»‡p."));
        if (companyType != null && companyType.startsWith("TRAVEL_")
                && documents.stream().noneMatch(d -> "TRAVEL_LICENSE".equals(d.kind())))
            throw new DomainException("Doanh nghiá»‡p lá»¯ hÃ nh cáº§n giáº¥y phÃ©p kinh doanh dá»‹ch vá»¥ lá»¯ hÃ nh.");
        for (var document : documents) {
            int inserted = db.sql("""
                    insert into org_company_document(company_id,verification_id,file_id,kind,doc_no,status)
                    select :companyId,:verificationId,:fileId,:kind,:docNo,'PENDING'
                    where exists(select 1 from sys_file where id=:fileId and purpose='DOCUMENT' and (company_id is null or company_id=:companyId))
                    """).param("companyId", c.companyId()).param("verificationId", saved.id()).param("fileId", document.fileId())
                    .param("kind", document.kind()).param("docNo", document.docNo()).update();
            if (inserted != 1) throw new DomainException("Tá»‡p giáº¥y tá» khÃ´ng tá»“n táº¡i hoáº·c khÃ´ng Ä‘Ãºng má»¥c Ä‘Ã­ch.");
        }
        db.sql("update org_company set verify_status='PENDING',verified_by=null,verified_at=null,updated_at=now() where id=?")
                .param(c.companyId()).update();
        return saved;
    }

    public CompanyVerificationResult latest(long companyId) {
        return db.sql("""
                select id,company_id,round_no,status,current_step,snapshot::text as snapshot_json
                from org_company_verification where company_id=? order by round_no desc limit 1
                """).param(companyId).query(CompanyVerificationResult.class).optional()
                .orElseThrow(() -> new DomainException("ChÆ°a cÃ³ há»“ sÆ¡ xÃ¡c minh doanh nghiá»‡p."));
    }

    public List<CompanyVerificationDocumentResult> documents(long companyId) {
        return db.sql("""
                select d.file_id,f.file_name,d.kind,d.doc_no,d.status,
                       '/api/v1/companies/' || d.company_id || '/verification/documents/' || d.file_id as download_url
                from org_company_document d join sys_file f on f.id=d.file_id
                where d.company_id=:companyId and d.verification_id=(select max(v.id) from org_company_verification v where v.company_id=:companyId)
                order by d.id
                """).param("companyId", companyId).query(CompanyVerificationDocumentResult.class).list();
    }

    @Transactional
    public CompanyVerificationResult review(long companyId, boolean approved, String reason, long reviewerId) {
        String status = approved ? "APPROVED" : "REJECTED";
        var result = db.sql("""
                update org_company_verification set status=:status,reviewed_by=:reviewerId,reviewed_at=now(),reject_reason=:reason,updated_at=now()
                where company_id=:companyId and status='SUBMITTED'
                returning id,company_id,round_no,status,current_step,snapshot::text as snapshot_json
                """).param("status", status).param("reviewerId", reviewerId).param("reason", reason).param("companyId", companyId)
                .query(CompanyVerificationResult.class).optional()
                .orElseThrow(() -> new DomainException("Há»“ sÆ¡ khÃ´ng chá» duyá»‡t."));
        db.sql("update org_company set verify_status=:status,verified_by=:reviewerId,verified_at=now(),updated_at=now() where id=:companyId")
                .param("status", approved ? "VERIFIED" : "REJECTED").param("reviewerId", reviewerId).param("companyId", companyId).update();
        db.sql("update org_company_document set status=:docStatus,reviewed_by=:reviewerId,reviewed_at=now(),review_note=:reason where verification_id=:verificationId and status='PENDING'")
                .param("docStatus", approved ? "APPROVED" : "REJECTED").param("reviewerId", reviewerId).param("reason", reason).param("verificationId", result.id()).update();
        return result;
    }
}
