package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.dto.command.CompanyVerificationCommand;
import com.unou.application.dto.command.CompanyVerificationDocumentCommand;
import com.unou.application.dto.result.CompanyVerificationResult;
import com.unou.application.port.in.CompanyVerificationUseCase;
import com.unou.presentation.rest.request.organization.CompanyVerificationDraftRequest;
import com.unou.presentation.rest.request.organization.CompanyVerificationSubmitRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/companies/{companyId}/verification")
public class CompanyVerificationController {
    private final CompanyVerificationUseCase verifications;

    @PutMapping("/draft")
    public CompanyVerificationResult saveDraft(@PathVariable @Positive long companyId,
                                                @Valid @RequestBody CompanyVerificationDraftRequest request) {
        return verifications.saveDraft(new CompanyVerificationCommand(companyId, request.currentStep(), request.snapshot().toString()));
    }

    @PostMapping("/submit")
    public CompanyVerificationResult submit(@PathVariable @Positive long companyId,
                                             @Valid @RequestBody CompanyVerificationSubmitRequest request) {
        List<CompanyVerificationDocumentCommand> documents = request.documents().stream()
                .map(d -> new CompanyVerificationDocumentCommand(d.kind(), d.fileId(), d.docNo())).toList();
        return verifications.submit(new CompanyVerificationCommand(companyId, (short) 5, request.snapshot().toString()), request.confirmed(), documents);
    }

    @GetMapping
    public CompanyVerificationResult latest(@PathVariable @Positive long companyId) { return verifications.latest(companyId); }

    @GetMapping("/documents")
    public List<com.unou.application.dto.result.CompanyVerificationDocumentResult> documents(@PathVariable @Positive long companyId) {
        return verifications.documents(companyId);
    }
}
