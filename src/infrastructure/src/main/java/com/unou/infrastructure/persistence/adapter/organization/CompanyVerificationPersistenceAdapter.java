package com.unou.infrastructure.persistence.adapter.organization;

import com.unou.application.dto.command.CompanyVerificationCommand;
import com.unou.application.dto.result.CompanyVerificationResult;
import com.unou.application.dto.command.CompanyVerificationDocumentCommand;
import com.unou.application.port.out.CompanyVerificationPort;
import com.unou.infrastructure.persistence.repository.organization.CompanyVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CompanyVerificationPersistenceAdapter implements CompanyVerificationPort {
    private final CompanyVerificationRepository verifications;
    @Override public CompanyVerificationResult saveDraft(CompanyVerificationCommand command) { return verifications.saveDraft(command); }
    @Override public CompanyVerificationResult submit(CompanyVerificationCommand command, List<CompanyVerificationDocumentCommand> documents) { return verifications.submit(command, documents); }
    @Override public CompanyVerificationResult latest(long companyId) { return verifications.latest(companyId); }
    @Override public CompanyVerificationResult review(long companyId, boolean approved, String reason, long reviewerId) { return verifications.review(companyId, approved, reason, reviewerId); }
    @Override public List<com.unou.application.dto.result.CompanyVerificationDocumentResult> documents(long companyId) { return verifications.documents(companyId); }
}
