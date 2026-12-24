package com.unou.application.port.in;

import com.unou.application.dto.command.CompanyVerificationCommand;
import com.unou.application.dto.result.CompanyVerificationResult;
import com.unou.application.dto.result.CompanyVerificationDocumentResult;
import com.unou.application.dto.command.CompanyVerificationDocumentCommand;
import java.util.List;

public interface CompanyVerificationUseCase {
    CompanyVerificationResult saveDraft(CompanyVerificationCommand command);
    CompanyVerificationResult submit(CompanyVerificationCommand command, boolean confirmed, List<CompanyVerificationDocumentCommand> documents);
    CompanyVerificationResult latest(long companyId);
    CompanyVerificationResult review(long companyId, boolean approved, String reason, long reviewerId);
    java.util.List<CompanyVerificationDocumentResult> documents(long companyId);
}
