package com.unou.application.dto.result;

import java.time.Instant;

public record EventTaskResult(Long id, Long eventId, Long phaseId, String title, Long assigneeId,
                              Instant dueAt, String status, Instant doneAt) {
}
