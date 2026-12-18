package com.unou.presentation.rest.request.auth.customer;

import com.unou.application.dto.command.AuthOtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerOtpRequest(@NotBlank String phone, @NotNull AuthOtpPurpose purpose) {}
