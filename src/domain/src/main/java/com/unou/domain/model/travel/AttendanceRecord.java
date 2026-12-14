package com.unou.domain.model.travel;

import java.time.Instant;

public record AttendanceRecord(Long id, Long eventId, Long stopId, Long participantId, String participantName,
                               String phone, String status, String method, Instant checkedAt, Long checkedBy) {
}
