package com.unou.application.port.in;

import com.unou.domain.model.travel.Booking;

public interface LookupBookingUseCase { Booking execute(String code, String phone); }
