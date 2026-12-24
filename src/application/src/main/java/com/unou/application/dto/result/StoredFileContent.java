package com.unou.application.dto.result;

public record StoredFileContent(String fileName, String mimeType, byte[] content) {}
