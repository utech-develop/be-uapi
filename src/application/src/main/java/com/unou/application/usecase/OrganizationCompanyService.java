package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.Decision;
import com.unou.application.dto.command.OrganizationCommands.DocumentForm;
import com.unou.application.dto.command.OrganizationCommands.Profile;
import com.unou.application.dto.command.OrganizationCommands.SettingForm;
import com.unou.application.dto.result.OrganizationResults.Company;
import com.unou.application.dto.result.OrganizationResults.Document;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Setting;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.OrganizationCompanyUseCase;
import com.unou.application.port.out.OrganizationCompanyPort;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class OrganizationCompanyService implements OrganizationCompanyUseCase {
    private final OrganizationCompanyPort port;

    @Override
    @Transactional
    public Id createCompany(Profile form) {
        var company = port.createCompany(form);
        if (port.insertOwner(company.id(), form.actorUserId()) != 1)
            throw new ApplicationException("Không thể tạo chủ doanh nghiệp");
        return company;
    }

    @Override
    @Transactional(readOnly = true)
    public Company profile(long companyId) {
        return port.profile(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    @Transactional
    public Id updateProfile(long companyId, Profile form) {
        return port.updateProfile(companyId, form)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy doanh nghiệp"));
    }

    @Override
    @Transactional
    public Id submitDocument(long companyId, DocumentForm form) {
        if (port.markPending(companyId) == 0) throw new ResourceNotFoundException("Doanh nghiệp chưa hoạt động");
        return port.insertDocument(companyId, form);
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
        int changed = port.reviewCompany(companyId, form, form.approved() ? "VERIFIED" : "REJECTED");
        if (changed == 0) throw new ApplicationException("Hồ sơ không chờ duyệt");
        if (form.approved() && port.hasExpiredDocuments(companyId)) throw new ApplicationException("Giấy tờ đã hết hạn");
        if (port.reviewDocuments(companyId, form, form.approved() ? "APPROVED" : "REJECTED") == 0)
            throw new ApplicationException("Không có giấy tờ chờ duyệt");
        return new Id(companyId);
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
