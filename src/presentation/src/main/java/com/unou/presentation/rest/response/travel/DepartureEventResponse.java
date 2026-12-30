package com.unou.presentation.rest.response.travel;

import java.time.LocalDate;

public record DepartureEventResponse(Long id, Long tourId, LocalDate departDate, Long adultPrice, Long childPrice,
        Short capacity, Short seatsHeld, String status, String eventCode) {}
