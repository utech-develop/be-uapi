package com.unou.application.usecase;

import com.unou.application.dto.result.StoredFileResult;
import com.unou.application.dto.result.StoredFileContent;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.TourImageFileUseCase;
import com.unou.application.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class TourImageFileService implements TourImageFileUseCase {
    private final FileStoragePort storage;
    @Override public StoredFileResult upload(Long companyId, String fileName, String mimeType, byte[] content, Long actorUserId) {
        if (companyId == null || fileName == null || fileName.isBlank() || content == null || content.length == 0 || content.length > 10L * 1024 * 1024
                || mimeType == null || !Set.of("image/jpeg", "image/png").contains(mimeType.toLowerCase()))
            throw new ApplicationException("Ảnh không hợp lệ. Chỉ nhận JPG hoặc PNG tối đa 10 MB.");
        return storage.upload(companyId, "TOUR_IMAGE", fileName, mimeType, content, actorUserId);
    }
    @Override public StoredFileContent download(Long companyId, Long fileId) { return storage.download(fileId, companyId, "TOUR_IMAGE"); }
}
