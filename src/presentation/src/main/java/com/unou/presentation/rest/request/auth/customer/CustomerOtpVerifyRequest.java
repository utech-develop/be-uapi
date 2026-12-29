package com.unou.presentation.rest.request.auth.customer;

import com.unou.application.dto.command.AuthOtpPurpose;
import com.unou.application.dto.command.ClientPlatform;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** phone hoặc email phải trùng với lúc xin mã. */
public record CustomerOtpVerifyRequest(
        @Size(max = 20) String phone,
        @Email @Size(max = 200) String email,
        @NotNull AuthOtpPurpose purpose,
        @NotBlank @Pattern(regexp="[0-9]{6}") String code,
        @Size(max=120) String fullName,
        @NotNull ClientPlatform platform,
        @Size(max=200) String deviceName) {}
