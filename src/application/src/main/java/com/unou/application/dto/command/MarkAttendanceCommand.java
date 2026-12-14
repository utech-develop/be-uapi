package com.unou.application.dto.command;

public record MarkAttendanceCommand(Long eventId, Long stopId, Long participantId, String ticketCode,
                                    String status, String method, Long checkedBy) {
}
