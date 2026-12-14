package com.unou.presentation.rest.response.travel;

import java.math.BigDecimal;
import java.time.Instant;

public record EventStopResponse(Long id, Long eventId, short sortOrder, String name, String address,
                                BigDecimal latitude, BigDecimal longitude, Instant gatherAt, Instant startAt,
                                Instant endAt, boolean requiresCheckin) {
}
