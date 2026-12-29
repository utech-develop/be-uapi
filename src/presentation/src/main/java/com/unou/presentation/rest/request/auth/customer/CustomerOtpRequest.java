package com.unou.presentation.rest.request.auth.customer;

import com.unou.application.dto.command.AuthOtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Gửi đúng một trong phone (nhận SMS) hoặc email (nhận email). */
public record CustomerOtpRequest(@Size(max = 20) String phone,
                                 @Email @Size(max = 200) String email,
                                 @NotNull AuthOtpPurpose purpose) {}
