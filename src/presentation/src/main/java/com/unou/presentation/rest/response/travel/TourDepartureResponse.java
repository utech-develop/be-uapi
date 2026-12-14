package com.unou.presentation.rest.response.travel;

import java.time.LocalDate;

public record TourDepartureResponse(Long id, Long tourId, LocalDate departDate, long adultPrice, Long childPrice,
                                    short capacity, short seatsHeld, String status) {
}
