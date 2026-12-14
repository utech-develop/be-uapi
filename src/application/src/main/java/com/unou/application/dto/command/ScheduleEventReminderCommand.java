package com.unou.application.dto.command;

import java.time.Instant;

public record ScheduleEventReminderCommand(Long eventId, Long stopId, String target, String channel,
                                           Integer offsetMinutes, Instant scheduledAt, String message, Long actorUserId) {
}
