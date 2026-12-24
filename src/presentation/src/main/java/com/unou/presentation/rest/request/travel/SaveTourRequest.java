package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SaveTourRequest(Long categoryId, @NotBlank @Size(max = 160) String slug,
                              @NotBlank @Size(min = 10, max = 120) String title, @NotNull @Positive short durationDays,
                              @NotNull @PositiveOrZero short durationNights, @NotBlank @Size(max = 120) String departFrom,
                              @Size(max = 200) String transport, String cancelPolicy, String description,
                              @NotNull Long actorUserId, @Size(max = 20) String code, @Size(max = 200) String summary,
                              @Size(max = 300) String meetingPoint, String saleMode,
                              @jakarta.validation.constraints.Min(2) @jakarta.validation.constraints.Max(500) Short privateMinPax,
                              @PositiveOrZero Long privateRefPrice) {
}
