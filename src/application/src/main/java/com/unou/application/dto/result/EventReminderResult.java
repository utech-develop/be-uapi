package com.unou.application.dto.result;

import java.time.Instant;

public record EventReminderResult(Long id, Long eventId, Long stopId, String target, String channel,
                                  Integer offsetMinutes, Instant scheduledAt, String message,
                                  String status, Instant sentAt) {
}
