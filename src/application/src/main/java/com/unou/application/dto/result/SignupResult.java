package com.unou.application.dto.result;

public record SignupResult(long signupId, int otpExpiresInSeconds, String developmentCode) {}
