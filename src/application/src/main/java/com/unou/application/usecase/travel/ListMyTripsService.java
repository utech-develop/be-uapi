package com.unou.application.usecase.travel;

import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ListMyTripsUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.application.dto.result.TravelResults.BookingResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListMyTripsService implements ListMyTripsUseCase {
    private final BookingRepositoryPort bookings;
    @Override public List<BookingResult> execute(Long userId) {
        if (userId == null) throw new ApplicationException("User id is required");
        return TravelResultMapper.toBookings(bookings.findByUserId(userId));
    }
}
