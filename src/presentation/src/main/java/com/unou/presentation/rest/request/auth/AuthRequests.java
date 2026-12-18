package com.unou.presentation.rest.request.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthRequests {
    private AuthRequests() {}

    public record Register(
            @NotBlank @Pattern(regexp = "^\\+?[0-9]{9,15}$") String phone,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 120) String fullName) {}

    public record Login(@NotBlank String phone, @NotBlank @Size(max = 72) String password) {}
}
