package com.unou.presentation.rest.request.auth.social;

import com.unou.application.dto.command.SocialProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SocialLinkRequest(@NotNull SocialProvider provider, @NotBlank @Size(max = 4096) String token) {}
