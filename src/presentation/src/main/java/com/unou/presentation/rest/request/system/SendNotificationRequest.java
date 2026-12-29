package com.unou.presentation.rest.request.system;

import com.unou.application.dto.command.EmailCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Admin gửi thông báo trong app cho một tài khoản. */
public record SendNotificationRequest(
        @NotNull @Positive Long userId,
        @Positive Long companyId,
        @NotNull EmailCategory category,
        @Size(max = 200) String title,
        @NotBlank String body,
        @Size(max = 500) String linkUrl,
        @Size(max = 40) String refType,
        @Positive Long refId) {}
