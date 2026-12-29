package com.unou.presentation.rest.request.auth.admin;

import com.unou.application.dto.command.ClientPlatform;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** phone hoặc email phải trùng với lúc xin mã. */
public record AdminOtpVerifyRequest(@Size(max = 20) String phone, @Email @Size(max = 200) String email,
                                    @NotBlank @Pattern(regexp="[0-9]{6}") String code,
                                    @NotNull ClientPlatform platform, @Size(max=200) String deviceName) {}
