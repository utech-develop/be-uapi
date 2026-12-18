package com.unou.presentation.rest.request.auth.customer;

import com.unou.application.dto.command.AuthOtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.unou.application.dto.command.ClientPlatform;

public record CustomerOtpVerifyRequest(
        @NotBlank String phone,
        @NotNull AuthOtpPurpose purpose,
        @NotBlank @Pattern(regexp="[0-9]{6}") String code,
        @Size(max=120) String fullName,
        @NotNull ClientPlatform platform,
        @Size(max=200) String deviceName) {}
