package com.unou.presentation.rest.request.auth.social;

import com.unou.application.dto.command.ClientPlatform;
import com.unou.application.dto.command.SocialProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @param token Google: ID token (JWT). Facebook: user access token.
 */
public record SocialLoginRequest(@NotNull SocialProvider provider, @NotBlank @Size(max = 4096) String token,
                                 @NotNull ClientPlatform platform, @Size(max = 200) String deviceName) {}
