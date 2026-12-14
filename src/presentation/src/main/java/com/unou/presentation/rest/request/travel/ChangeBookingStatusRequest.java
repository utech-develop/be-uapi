package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeBookingStatusRequest(@NotBlank String status,
                                         Long actorUserId, @Size(max = 500) String reason) {
}
