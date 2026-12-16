package com.unou.application.port.out;

import com.unou.application.dto.command.OrganizationCommands.Decision;
import com.unou.application.dto.command.OrganizationCommands.DocumentForm;
import com.unou.application.dto.command.OrganizationCommands.Profile;
import com.unou.application.dto.command.OrganizationCommands.SettingForm;
import com.unou.application.dto.result.OrganizationResults.Company;
import com.unou.application.dto.result.OrganizationResults.Document;
import com.unou.application.dto.result.OrganizationResults.Id;
import com.unou.application.dto.result.OrganizationResults.Setting;
import java.util.List;
import java.util.Optional;

public interface OrganizationCompanyPort {
    Id createCompany(Profile form);

    int insertOwner(long id, long userId);

    Optional<Company> profile(long companyId);

    Optional<Id> updateProfile(long companyId, Profile form);

    int markPending(long companyId);

    Id insertDocument(long companyId, DocumentForm form);

    List<Document> documents(long companyId, int page, int size);

    List<Company> pending(int page, int size);

    int reviewCompany(long companyId, Decision form, String status);

    int reviewDocuments(long companyId, Decision form, String status);

    boolean hasExpiredDocuments(long companyId);

    Id configure(long companyId, SettingForm form);

    List<Setting> settings(long companyId, int page, int size);
}
