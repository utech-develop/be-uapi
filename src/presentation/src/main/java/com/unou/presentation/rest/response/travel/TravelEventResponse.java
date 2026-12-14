package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record TravelEventResponse(Long id, Long companyId, Long ownerUserId, String code, String name, String kind,
                                  Long departureId, Instant startAt, Instant endAt, String meetingPoint,
                                  String contactName, String contactPhone, String status) {
}
