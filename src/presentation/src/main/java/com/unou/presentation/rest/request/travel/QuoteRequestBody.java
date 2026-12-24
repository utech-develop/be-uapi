package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record QuoteRequestBody(@NotBlank @Size(max=120) String contactName, @NotBlank @Size(max=20) String contactPhone,
        @Email @Size(max=200) String contactEmail, @Size(max=200) String groupName, boolean needVat,
        @NotNull @Positive Short adults, @PositiveOrZero Short children, @NotNull LocalDate desiredDate,
        @PositiveOrZero Short flexDays, @Size(max=300) String pickup, @PositiveOrZero Long budgetPerPax, String note) {}
