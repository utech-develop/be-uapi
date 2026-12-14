package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record AttendanceResponse(Long id, Long eventId, Long stopId, Long participantId, String participantName,
                                 String phone, String status, String method, Instant checkedAt, Long checkedBy) {
}
