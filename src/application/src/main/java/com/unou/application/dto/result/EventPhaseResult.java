package com.unou.application.dto.result;

import java.time.LocalDate;

public record EventPhaseResult(Long id, Long eventId, String name, short sortOrder, LocalDate startDate,
                               LocalDate endDate) {
}
