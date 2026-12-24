package com.unou.application.dto.result;

public record StoredFileResult(Long id, Long companyId, String fileName, String mimeType, long sizeBytes, String purpose) {}
