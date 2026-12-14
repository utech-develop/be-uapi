package com.unou.application.usecase.travel;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ChangeBookingStatusUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import com.unou.application.dto.result.TravelResults.BookingResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class ChangeBookingStatusService implements ChangeBookingStatusUseCase {
    private final BookingRepositoryPort bookings;
    @Override public BookingResult execute(ChangeBookingStatusCommand command) {
        if (command.targetStatus() == null || !Set.of("CONFIRMED", "PAID", "TICKETED", "CANCELLED", "EXPIRED").contains(command.targetStatus()))
            throw new ApplicationException("Unsupported booking status");
        return TravelResultMapper.toResult(bookings.changeStatus(command));
    }
}
