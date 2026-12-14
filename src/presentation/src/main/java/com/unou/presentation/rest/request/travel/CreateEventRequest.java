package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateEventRequest(Long companyId, @NotNull Long ownerUserId, @NotBlank @Size(max = 250) String name,
                                 String kind, Long departureId, @NotNull Instant startAt, @NotNull Instant endAt,
                                 @Size(max = 300) String meetingPoint, @Size(max = 120) String contactName,
                                 @Size(max = 20) String contactPhone, String description) {
}
