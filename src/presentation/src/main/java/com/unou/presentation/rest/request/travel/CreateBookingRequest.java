package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBookingRequest(@NotNull Long departureId, Long userId,
                                   @NotBlank @Size(max = 120) String contactName,
                                   @NotBlank @Size(max = 20) String contactPhone,
                                   @Email @Size(max = 200) String contactEmail,
                                   @Min(1) short adults, @Min(0) short children,
                                   @Size(max = 2000) String description) {
}
