package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record EventReminderResponse(Long id, Long eventId, Long stopId, String target, String channel,
                                    Integer offsetMinutes, Instant scheduledAt, String message,
                                    String status, Instant sentAt) {
}
