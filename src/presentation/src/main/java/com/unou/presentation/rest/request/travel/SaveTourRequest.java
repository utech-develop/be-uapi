package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SaveTourRequest(Long categoryId, @NotBlank @Size(max = 160) String slug,
                              @NotBlank @Size(max = 250) String title, @NotNull @Positive short durationDays,
                              @NotNull @PositiveOrZero short durationNights, @NotBlank @Size(max = 120) String departFrom,
                              @Size(max = 200) String transport, String cancelPolicy, String description,
                              @NotNull Long actorUserId) {
}
