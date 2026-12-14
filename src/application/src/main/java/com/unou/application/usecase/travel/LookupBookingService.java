package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.LookupBookingUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LookupBookingService implements LookupBookingUseCase {
    private final BookingRepositoryPort bookings;
    @Override public Booking execute(String code, String phone) {
        return bookings.findByCodeAndPhone(code, phone).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }
}
