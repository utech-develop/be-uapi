package com.unou.application.dto.command;

public record CompanyVerificationCommand(long companyId, short currentStep, String snapshotJson) {}
