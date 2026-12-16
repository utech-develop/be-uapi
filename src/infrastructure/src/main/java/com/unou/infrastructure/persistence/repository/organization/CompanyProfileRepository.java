package com.unou.infrastructure.persistence.repository.organization;

import com.unou.application.dto.command.OrganizationCommands.Decision;
import com.unou.application.dto.command.OrganizationCommands.Profile;
import com.unou.application.dto.result.OrganizationResults.Id;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CompanyProfileRepository {
    private final JdbcClient db;

    public Optional<Id> updateProfile(long companyId, Profile form) {
        return db.sql("""
                update org_company set slug=:slug,name=trim(:name),tax_code=:taxCode,hotline=:hotline,email=:email,
                    address=:address,logo_url=:logoUrl,description=:description,updated_by=:actorUserId,updated_at=now(),
                    verify_status='UNVERIFIED',verified_at=null,verified_by=null,verify_note=null
                where id=:id returning id
                """)
                .param("slug", form.slug())
                .param("name", form.name())
                .param("taxCode", form.taxCode())
                .param("hotline", form.hotline())
                .param("email", form.email())
                .param("address", form.address())
                .param("logoUrl", form.logoUrl())
                .param("description", form.description())
                .param("actorUserId", form.actorUserId()).param("id", companyId).query(Id.class).optional();
    }

    public int markPending(long companyId) {
        return db.sql("""
                update org_company set verify_status='PENDING',verified_at=null,verified_by=null,verify_note=null
                where id=? and status='ACTIVE'
                """).param(companyId).update();
    }

    public int reviewCompany(long companyId, Decision form, String status) {
        return db.sql("""
                update org_company set verify_status=?,verified_by=?,verified_at=now(),verify_note=?,updated_at=now()
                where id=? and verify_status='PENDING' and status='ACTIVE'
                """).params(status, form.actorUserId(), form.note(), companyId).update();
    }

    public Optional<Long> lockActiveCompany(long companyId) {
        return db.sql("select id from org_company where id=? and status='ACTIVE' for update")
                .param(companyId).query(Long.class).optional();
    }
}
