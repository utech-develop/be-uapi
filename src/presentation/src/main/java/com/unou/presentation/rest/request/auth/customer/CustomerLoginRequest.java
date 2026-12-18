package com.unou.presentation.rest.request.auth.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerLoginRequest(@NotBlank String phone, @NotBlank @Size(max = 72) String password) {}
