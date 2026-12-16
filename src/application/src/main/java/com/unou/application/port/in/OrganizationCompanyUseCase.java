package com.unou.application.port.in;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.dto.result.OrganizationResults.*;
import java.util.List;
import java.time.YearMonth;

public interface OrganizationCompanyUseCase {
    Id createCompany(Profile form);

    Company profile(long companyId);

    Id updateProfile(long companyId, Profile form);

    Id submitDocument(long companyId, DocumentForm form);

    List<Document> documents(long companyId, int page, int size);

    List<Company> pending(int page, int size);

    Id verify(long companyId, Decision form);

    Id configure(long companyId, SettingForm form);

    List<Setting> settings(long companyId, int page, int size);
}
