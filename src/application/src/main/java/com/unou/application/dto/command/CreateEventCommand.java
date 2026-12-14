package com.unou.application.dto.command;

import java.time.Instant;

public record CreateEventCommand(Long companyId, Long ownerUserId, String name, String kind, Long departureId,
                                 Instant startAt, Instant endAt, String meetingPoint, String contactName,
                                 String contactPhone, String description) {
}
