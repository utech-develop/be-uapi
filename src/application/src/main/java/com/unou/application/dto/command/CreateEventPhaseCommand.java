package com.unou.application.dto.command;

import java.time.LocalDate;

public record CreateEventPhaseCommand(Long eventId, String name, short sortOrder, LocalDate startDate,
                                      LocalDate endDate, String description, Long actorUserId) {
}
