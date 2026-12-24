package com.unou.application.dto.result;

public record CompanyVerificationResult(long id, long companyId, short roundNo, String status,
                                        short currentStep, String snapshotJson) {}
