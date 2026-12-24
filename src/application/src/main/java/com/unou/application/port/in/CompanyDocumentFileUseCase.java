package com.unou.application.port.in;

import com.unou.application.dto.result.StoredFileContent;
import com.unou.application.dto.result.StoredFileResult;

public interface CompanyDocumentFileUseCase {
    StoredFileResult upload(Long companyId, String fileName, String mimeType, byte[] content, Long actorUserId);
    StoredFileContent download(Long companyId, Long fileId);
}
