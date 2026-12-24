package com.unou.application.usecase;

import com.unou.application.dto.result.StoredFileContent;
import com.unou.application.dto.result.StoredFileResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.CompanyDocumentFileUseCase;
import com.unou.application.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class CompanyDocumentFileService implements CompanyDocumentFileUseCase {
    private static final long MAX_BYTES = 15L * 1024 * 1024;
    private static final Set<String> TYPES = Set.of("application/pdf", "image/jpeg", "image/png");
    private final FileStoragePort storage;
    @Override public StoredFileResult upload(Long companyId, String fileName, String mimeType, byte[] content, Long actorUserId) {
        if (companyId == null || fileName == null || fileName.isBlank() || content == null || content.length == 0 || content.length > MAX_BYTES
                || mimeType == null || !TYPES.contains(mimeType.toLowerCase())) throw new ApplicationException("Tệp không hợp lệ. Chỉ nhận PDF, JPG, PNG tối đa 15 MB.");
        return storage.upload(companyId, "DOCUMENT", fileName, mimeType, content, actorUserId);
    }
    @Override public StoredFileContent download(Long companyId, Long fileId) { return storage.download(fileId, companyId, "DOCUMENT"); }
}
