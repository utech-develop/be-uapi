package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.LookupBookingUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import com.unou.application.dto.result.TravelResults.BookingResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LookupBookingService implements LookupBookingUseCase {
    private final BookingRepositoryPort bookings;
    @Override public BookingResult execute(String code, String phone) {
        return bookings.findByCodeAndPhone(code, phone).map(TravelResultMapper::toResult)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }
}
