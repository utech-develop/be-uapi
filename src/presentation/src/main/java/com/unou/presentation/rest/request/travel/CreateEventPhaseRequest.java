package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateEventPhaseRequest(@NotBlank @Size(max = 200) String name, short sortOrder,
                                      LocalDate startDate, LocalDate endDate, String description, Long actorUserId) {
}
