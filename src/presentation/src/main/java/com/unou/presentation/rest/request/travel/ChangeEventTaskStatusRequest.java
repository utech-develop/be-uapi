package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;

public record ChangeEventTaskStatusRequest(@NotBlank String status, Long actorUserId) {
}
