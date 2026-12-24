package com.unou.presentation.rest.request.organization;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BusinessSignupRequest(@NotBlank String accountType, @NotBlank @Size(max=120) String fullName,
                                    @NotBlank @Size(max=20) String phone, @NotBlank @Email @Size(max=200) String email,
                                    @Size(max=200) String companyName, @Size(max=16) String companyType,
                                    @Size(max=20) String inviteCode, @NotNull Boolean termsAccepted) {}
