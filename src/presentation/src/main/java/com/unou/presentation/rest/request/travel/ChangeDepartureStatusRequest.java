package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChangeDepartureStatusRequest(@NotBlank String status, @NotNull Long actorUserId) {
}
