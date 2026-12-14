package com.unou.application.dto.result;

import java.time.LocalDate;

public record TourDepartureResult(Long id, Long tourId, LocalDate departDate, long adultPrice, Long childPrice,
                                  short capacity, short seatsHeld, String status) {
}
