package com.unou.application.dto.result;

public record CompanyVerificationDocumentResult(Long fileId, String fileName, String kind, String docNo, String status,
        String downloadUrl) {}
