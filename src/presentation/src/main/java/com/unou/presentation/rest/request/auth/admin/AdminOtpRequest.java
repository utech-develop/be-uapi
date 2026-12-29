package com.unou.presentation.rest.request.auth.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** Gửi đúng một trong phone (nhận SMS) hoặc email (nhận email). */
public record AdminOtpRequest(@Size(max = 20) String phone, @Email @Size(max = 200) String email) {}
