package com.unou.presentation.rest.response.travel;

import java.time.LocalDate;

public record EventPhaseResponse(Long id, Long eventId, String name, short sortOrder,
                                 LocalDate startDate, LocalDate endDate) {
}
