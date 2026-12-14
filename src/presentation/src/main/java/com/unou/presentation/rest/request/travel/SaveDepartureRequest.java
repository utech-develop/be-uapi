package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

public record SaveDepartureRequest(@NotNull LocalDate departDate, @PositiveOrZero long adultPrice,
                                   @PositiveOrZero Long childPrice, @NotNull @Positive short capacity,
                                   String description, @NotNull Long actorUserId) {
}
