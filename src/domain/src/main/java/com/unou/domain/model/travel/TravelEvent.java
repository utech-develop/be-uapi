package com.unou.domain.model.travel;

import java.time.Instant;

public record TravelEvent(Long id, Long companyId, Long ownerUserId, String code, String name, String kind,
                          Long departureId, Instant startAt, Instant endAt, String meetingPoint,
                          String contactName, String contactPhone, String status) {
}
