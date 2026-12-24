package com.unou.application.dto.command;

public record CompanyVerificationDocumentCommand(String kind, long fileId, String docNo) {}
