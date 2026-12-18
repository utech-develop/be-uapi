package com.unou.presentation.rest.request.system;

import jakarta.validation.constraints.NotBlank;

public record SettingUpsertRequest(@NotBlank String value, @NotBlank String settingGroup, boolean isPublic) {}
