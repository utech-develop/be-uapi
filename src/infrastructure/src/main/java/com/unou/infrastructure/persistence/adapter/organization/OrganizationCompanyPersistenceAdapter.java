package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.dto.command.OrganizationCommands.Decision;
import com.unou.application.dto.command.OrganizationCommands.DocumentForm;
import com.unou.application.dto.command.OrganizationCommands.Profile;
import com.unou.application.dto.command.OrganizationCommands.SettingForm;
import com.unou.application.dto.result.OrganizationResults.Company;
import com.unou.application.dto.result.OrganizationResults.Document;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Setting;
import com.unou.application.port.out.OrganizationCompanyPort;
import com.unou.infrastructure.persistence.entity.organization.CompanyJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.VerificationStatus;
import com.unou.infrastructure.persistence.repository.organization.CompanyDocumentJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.CompanyDocumentRepository;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository;
import com.unou.infrastructure.persistence.repository.organization.CompanyJpaRepository.ProfileRow;
import com.unou.infrastructure.persistence.repository.organization.CompanyProfileRepository;
import com.unou.infrastructure.persistence.repository.organization.CompanySettingRepository;
import com.unou.infrastructure.persistence.repository.organization.EmployeeRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrganizationCompanyPersistenceAdapter implements OrganizationCompanyPort {
    private final CompanyJpaRepository companyJpaRepo;
    private final EmployeeRepository employeeRepo;
    private final CompanyProfileRepository companyProfileRepo;
    private final CompanyDocumentRepository companyDocumentRepo;
    private final CompanyDocumentJpaRepository companyDocumentJpaRepo;
    private final CompanySettingRepository companySettingRepo;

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
        return new Id(companyJpaRepo.saveAndFlush(company).getId());
    }

    @Override
    public int insertOwner(long id, long userId) {
        return employeeRepo.insertOwner(id, userId);
    }

    @Override
    public Optional<Company> profile(long companyId) {
        return companyJpaRepo.findProfileById(companyId).map(this::profile);
    }

    @Override
    public Optional<Id> updateProfile(long companyId, Profile form) {
        return companyProfileRepo.updateProfile(companyId, form);
    }

    @Override
    public int markPending(long companyId) {
        return companyProfileRepo.markPending(companyId);
    }

    @Override
    public Id insertDocument(long companyId, DocumentForm form) {
        return companyDocumentRepo.insertDocument(companyId, form);
    }

    @Override
    public List<Document> documents(long companyId, int page, int size) {
        return companyDocumentJpaRepo.findByCompany_IdOrderByIdDesc(companyId, PageRequest.of(page, size))
                .stream().map(d -> new Document(d.id(), d.kind().name(), d.fileUrl(), d.expiryDate(),
                        d.status().name(), d.reviewNote())).toList();
    }

    @Override
    public List<Company> pending(int page, int size) {
        return companyJpaRepo.findByVerificationStatusOrderByCreatedAtAscIdAsc(VerificationStatus.PENDING, PageRequest.of(page, size))
                .stream().map(this::profile).toList();
    }

    @Override
    public int reviewCompany(long companyId, Decision form, String status) {
        return companyProfileRepo.reviewCompany(companyId, form, status);
    }

    @Override
    public int reviewDocuments(long companyId, Decision form, String status) {
        return companyDocumentRepo.reviewDocuments(companyId, form, status);
    }

    @Override
    public boolean hasExpiredDocuments(long companyId) {
        return companyDocumentRepo.hasExpiredDocuments(companyId);
    }

    @Override
    public Id configure(long companyId, SettingForm form) {
        return companySettingRepo.configure(companyId, form);
    }

    @Override
    public List<Setting> settings(long companyId, int page, int size) {
        return companySettingRepo.settings(companyId, page, size);
    }

    private Company profile(ProfileRow c) {
        return new Company(c.id(), c.slug(), c.name(), c.taxCode(), c.hotline(), c.email(),
                c.address(), c.logoUrl(), c.description(), c.verificationStatus().name(), c.verifyNote());
    }
}
