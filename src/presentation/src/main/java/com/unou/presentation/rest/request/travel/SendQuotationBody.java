package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SendQuotationBody(@NotBlank String priceMode, @PositiveOrZero Long adultPrice,
        @PositiveOrZero Long childPrice, @NotNull @PositiveOrZero Long totalAmount,
        @Min(0) @Max(100) short depositPercent, @NotNull LocalDate departDate,
        @NotNull LocalDate validUntil, String adjustments, @NotNull Long actorUserId, String description) {}
