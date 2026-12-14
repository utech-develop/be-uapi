package com.unou.application.dto.command;

import java.time.LocalDate;

public record SaveDepartureCommand(Long id, Long tourId, LocalDate departDate, long adultPrice, Long childPrice,
                                   short capacity, String description, Long actorUserId) {
}
