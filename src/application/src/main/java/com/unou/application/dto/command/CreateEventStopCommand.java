package com.unou.application.dto.command;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateEventStopCommand(Long eventId, short sortOrder, String name, String address,
                                     BigDecimal latitude, BigDecimal longitude, Instant gatherAt,
                                     Instant startAt, Instant endAt, boolean requiresCheckin,
                                     String description, Long actorUserId) {
}
