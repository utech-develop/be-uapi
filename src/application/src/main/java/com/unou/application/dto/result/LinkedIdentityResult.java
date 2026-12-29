package com.unou.application.dto.result;

import com.unou.application.dto.command.SocialProvider;
import java.time.Instant;

/** Một tài khoản mạng xã hội đã liên kết với user. */
public record LinkedIdentityResult(SocialProvider provider, String email, String displayName,
                                   Instant linkedAt, Instant lastUsedAt) {}
