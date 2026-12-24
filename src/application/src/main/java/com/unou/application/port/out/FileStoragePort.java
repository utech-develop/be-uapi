package com.unou.application.port.out;

import com.unou.application.dto.result.StoredFileContent;
import com.unou.application.dto.result.StoredFileResult;

public interface FileStoragePort {
    StoredFileResult upload(Long companyId, String purpose, String fileName, String mimeType, byte[] content, Long actorUserId);
    StoredFileContent download(Long fileId, Long companyId, String purpose);
}
