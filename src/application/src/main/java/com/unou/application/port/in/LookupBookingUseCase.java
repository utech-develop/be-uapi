package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.BookingResult;

public interface LookupBookingUseCase { BookingResult execute(String code, String phone); }
