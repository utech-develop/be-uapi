package com.unou.presentation.rest.request.auth.admin;

import jakarta.validation.constraints.NotBlank;

public record AdminOtpRequest(@NotBlank String phone) {}
