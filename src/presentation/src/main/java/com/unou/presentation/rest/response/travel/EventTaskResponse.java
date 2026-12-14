package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record EventTaskResponse(Long id, Long eventId, Long phaseId, String title, Long assigneeId,
                                Instant dueAt, String status, Instant doneAt) {
}
