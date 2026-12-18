package com.unou.presentation.rest.request.auth.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminLoginRequest(@NotBlank String phone, @NotBlank @Size(max = 72) String password) {}
