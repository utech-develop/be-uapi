package com.unou.infrastructure.persistence.adapter;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.out.OrganizationCompanyPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.*;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.simple.JdbcClient;
import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;

@Component
@RequiredArgsConstructor
public class OrganizationCompanyAdapter implements OrganizationCompanyPort {
    private final JdbcClient db;
    private final CompanyJpaRepository companies;
    private static final String PROFILE = """
            select id,slug,name,tax_code,hotline,email,address,logo_url,description,verify_status,verify_note
              from org_company
            """;

    @Override
    public Id createCompany(Profile form) {
        var company = new CompanyJpaEntity();
        company.setName(form.name().strip());
        company.setSlug(form.slug());
        company.setHotline(form.hotline());
        company.setLogoUrl(form.logoUrl());
        company.setDescription(form.description());
        company.setEmail(form.email());
        company.setAddress(form.address());
        company.setTaxCode(form.taxCode());
        company.setOwnerUserId(form.actorUserId());
        company.setCreatedBy(form.actorUserId());
        long id = companies.saveAndFlush(company).getId();
        db.sql("""
                insert into org_employee(company_id,user_id,code,full_name,phone,email,access_role,status)
                select ?,id,'OWNER',full_name,phone,email,'OWNER','ACTIVE' from sys_user where id=?
                """).params(id, form.actorUserId()).update();
        return new Id(id);
    }

    @Override
    public Company profile(long companyId) {
        return db.sql(PROFILE + " where id=?").param(companyId).query(Company.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    public Id updateProfile(long companyId, Profile form) {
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
                .param("actorUserId", form.actorUserId()).param("id", companyId).query(Id.class).optional()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    public Id submitDocument(long companyId, DocumentForm form) {
        if (db.sql("""
                update org_company set verify_status='PENDING',verified_at=null,verified_by=null,verify_note=null
                where id=? and status='ACTIVE'
                """).param(companyId).update() == 0) throw new ResourceNotFoundException("Doanh nghiệp chưa hoạt động");
        return db.sql("""
                insert into org_company_document(company_id,kind,file_url,expiry_date,created_by)
                values (:cid,:kind,:fileUrl,:expiryDate,:actorUserId) returning id
                """)
                .param("kind", form.kind())
                .param("fileUrl", form.fileUrl())
                .param("expiryDate", form.expiryDate())
                .param("actorUserId", form.actorUserId()).param("cid", companyId).query(Id.class).single();
    }

    @Override
    public List<Document> documents(long companyId, int page, int size) {
        return db.sql("""
                select id,kind,file_url,expiry_date,status,review_note from org_company_document
                where company_id=? order by id desc limit ? offset ?
                """).params(companyId, size, page * size).query(Document.class).list();
    }

    @Override
    public List<Company> pending(int page, int size) {
        return db.sql(PROFILE + " where verify_status='PENDING' order by created_at,id limit ? offset ?")
                .params(size, page * size).query(Company.class).list();
    }

    @Override
    public Id verify(long companyId, Decision form) {
        int changed = db.sql("""
                update org_company set verify_status=?,verified_by=?,verified_at=now(),verify_note=?,updated_at=now()
                where id=? and verify_status='PENDING' and status='ACTIVE'
                """).params(form.approved() ? "VERIFIED" : "REJECTED", form.actorUserId(), form.note(), companyId).update();
        if (changed == 0) throw new ApplicationException("Hồ sơ không chờ duyệt");
        if (form.approved() && db.sql("""
                select exists(select 1 from org_company_document where company_id=? and status='PENDING'
                              and expiry_date <= current_date)
                """).param(companyId).query(Boolean.class).single()) throw new ApplicationException("Giấy tờ đã hết hạn");
        if (db.sql("""
                update org_company_document set status=?,reviewed_by=?,reviewed_at=now(),review_note=?
                where company_id=? and status='PENDING'
                """).params(form.approved() ? "APPROVED" : "REJECTED", form.actorUserId(), form.note(), companyId).update() == 0)
            throw new ApplicationException("Không có giấy tờ chờ duyệt");
        return new Id(companyId);
    }

    @Override
    public Id configure(long companyId, SettingForm form) {
        String table = switch (form.kind()) {
            case "DEPARTMENT" -> "org_department";
            case "POSITION" -> "org_position";
            case "EVENT_ROLE" -> "org_event_role";
            default -> throw new ApplicationException("Loại cấu hình không hợp lệ");
        };
        return db.sql("insert into " + table + """
                 (company_id,code,name) values (?,?,trim(?))
                on conflict(company_id,code) do update set name=excluded.name,updated_at=now() returning id
                """).params(companyId, form.code(), form.name()).query(Id.class).single();
    }

    @Override
    public List<Setting> settings(long companyId, int page, int size) {
        return db.sql("""
                select id,'DEPARTMENT' kind,code,name from org_department where company_id=?
                union all select id,'POSITION',code,name from org_position where company_id=?
                union all select id,'EVENT_ROLE',code,name from org_event_role where company_id=?
                order by kind,id limit ? offset ?
                """).params(companyId, companyId, companyId, size, page * size).query(Setting.class).list();
    }
}
