package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateEventTaskRequest(Long phaseId, @NotBlank @Size(max = 250) String title, Long assigneeId,
                                     Instant dueAt, String description, Long actorUserId) {
}
