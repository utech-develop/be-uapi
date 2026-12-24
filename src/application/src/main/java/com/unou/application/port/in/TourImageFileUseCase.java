package com.unou.application.port.in;

import com.unou.application.dto.result.StoredFileResult;
import com.unou.application.dto.result.StoredFileContent;

public interface TourImageFileUseCase {
    StoredFileResult upload(Long companyId, String fileName, String mimeType, byte[] content, Long actorUserId);
    StoredFileContent download(Long companyId, Long fileId);
}
