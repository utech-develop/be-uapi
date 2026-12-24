package com.unou.application.usecase;

import com.unou.application.dto.command.CompanyVerificationCommand;
import com.unou.application.dto.result.CompanyVerificationResult;
import com.unou.application.dto.command.CompanyVerificationDocumentCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.CompanyVerificationUseCase;
import com.unou.application.port.out.CompanyVerificationPort;
import com.unou.domain.exception.DomainException;
import java.util.List;
import java.util.function.Supplier;

public class CompanyVerificationService implements CompanyVerificationUseCase {
    private final CompanyVerificationPort verifications;
    public CompanyVerificationService(CompanyVerificationPort verifications) { this.verifications = verifications; }

    @Override public CompanyVerificationResult saveDraft(CompanyVerificationCommand command) {
        validate(command);
        return translate(() -> verifications.saveDraft(command));
    }

    @Override public CompanyVerificationResult submit(CompanyVerificationCommand command, boolean confirmed, List<CompanyVerificationDocumentCommand> documents) {
        validate(command);
        if (command.currentStep() != 5) throw new ApplicationException("Hoàn thành đủ 5 bước trước khi gửi xác minh.");
        if (!confirmed) throw new ApplicationException("Cần xác nhận thông tin là đúng.");
        if (documents == null || documents.stream().noneMatch(d -> "BUSINESS_REG".equals(d.kind())))
            throw new ApplicationException("Tải giấy chứng nhận đăng ký doanh nghiệp.");
        return translate(() -> verifications.submit(command, documents));
    }

    @Override public CompanyVerificationResult latest(long companyId) { return translate(() -> verifications.latest(companyId)); }
    @Override public CompanyVerificationResult review(long companyId, boolean approved, String reason, long reviewerId) {
        if (!approved && (reason == null || reason.isBlank())) throw new ApplicationException("Cần lý do từ chối.");
        return translate(() -> verifications.review(companyId, approved, reason, reviewerId));
    }
    @Override public List<com.unou.application.dto.result.CompanyVerificationDocumentResult> documents(long companyId) { return translate(() -> verifications.documents(companyId)); }

    private <T> T translate(Supplier<T> action) {
        try { return action.get(); }
        catch (DomainException ex) { throw new ApplicationException(ex.getMessage(), ex); }
    }

    private void validate(CompanyVerificationCommand command) {
        if (command.currentStep() < 1 || command.currentStep() > 5) throw new ApplicationException("Bước xác minh phải từ 1 đến 5.");
        if (command.snapshotJson() == null || command.snapshotJson().isBlank()) throw new ApplicationException("Thông tin hồ sơ không được để trống.");
        if (command.snapshotJson().length() > 100_000) throw new ApplicationException("Hồ sơ xác minh vượt quá dung lượng cho phép.");
    }
}
