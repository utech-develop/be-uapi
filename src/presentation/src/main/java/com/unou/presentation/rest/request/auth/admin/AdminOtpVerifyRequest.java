package com.unou.presentation.rest.request.auth.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import com.unou.application.dto.command.ClientPlatform;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminOtpVerifyRequest(@NotBlank String phone, @NotBlank @Pattern(regexp="[0-9]{6}") String code,
                                    @NotNull ClientPlatform platform, @Size(max=200) String deviceName) {}
