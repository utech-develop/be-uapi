package com.unou.presentation.rest.request.auth.session;

import jakarta.validation.constraints.NotBlank;
public record RefreshTokenRequest(@NotBlank String refreshToken) {}
