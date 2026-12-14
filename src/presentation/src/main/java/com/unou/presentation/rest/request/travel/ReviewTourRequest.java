package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewTourRequest(@NotNull Boolean approved, @NotNull Long reviewerId, @Size(max = 500) String reviewNote) {
}
