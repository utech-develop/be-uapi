package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import com.unou.application.port.out.OrganizationCompanyPort;
import lombok.RequiredArgsConstructor;
import com.unou.application.exception.ApplicationException;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationCompanyService implements OrganizationCompanyUseCase {
    private final OrganizationCompanyPort port;

    @Override
    @Transactional
    public Id createCompany(Profile form) {
        return port.createCompany(form);
    }

    @Override
    @Transactional(readOnly = true)
    public Company profile(long companyId) {
        return port.profile(companyId);
    }

    @Override
    @Transactional
    public Id updateProfile(long companyId, Profile form) {
        return port.updateProfile(companyId, form);
    }

    @Override
    @Transactional
    public Id submitDocument(long companyId, DocumentForm form) {
        return port.submitDocument(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Document> documents(long companyId, int page, int size) {
        return port.documents(companyId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> pending(int page, int size) {
        return port.pending(page, size);
    }

    @Override
    @Transactional
    public Id verify(long companyId, Decision form) {
        if (!form.approved() && (form.note() == null || form.note().isBlank())) {
            throw new ApplicationException("Cần lý do từ chối");
        }
        return port.verify(companyId, form);
    }

    @Override
    @Transactional
    public Id configure(long companyId, SettingForm form) {
        return port.configure(companyId, form);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Setting> settings(long companyId, int page, int size) {
        return port.settings(companyId, page, size);
    }
}
