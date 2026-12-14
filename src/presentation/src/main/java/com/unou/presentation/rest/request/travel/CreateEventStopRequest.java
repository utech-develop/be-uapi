package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateEventStopRequest(@NotNull @PositiveOrZero short sortOrder, @NotBlank @Size(max = 200) String name,
                                     @Size(max = 300) String address, BigDecimal latitude, BigDecimal longitude,
                                     Instant gatherAt, Instant startAt, Instant endAt, boolean requiresCheckin,
                                     String description, Long actorUserId) {
}
