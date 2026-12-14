package com.unou.application.dto.command;

import java.time.Instant;

public record CreateEventTaskCommand(Long eventId, Long phaseId, String title, Long assigneeId,
                                     Instant dueAt, String description, Long actorUserId) {
}
