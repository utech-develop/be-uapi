package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record ScheduleEventReminderRequest(Long stopId, @NotBlank String target, @NotBlank String channel,
                                           Integer offsetMinutes, @NotNull Instant scheduledAt,
                                           @NotBlank @Size(max = 640) String message, Long actorUserId) {
}
