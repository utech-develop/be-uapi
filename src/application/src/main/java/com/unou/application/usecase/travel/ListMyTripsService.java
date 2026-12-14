package com.unou.application.usecase.travel;

import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ListMyTripsUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListMyTripsService implements ListMyTripsUseCase {
    private final BookingRepositoryPort bookings;
    @Override public List<Booking> execute(Long userId) {
        if (userId == null) throw new ApplicationException("User id is required");
        return bookings.findByUserId(userId);
    }
}
