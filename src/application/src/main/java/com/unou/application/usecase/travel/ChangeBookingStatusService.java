package com.unou.application.usecase.travel;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ChangeBookingStatusUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class ChangeBookingStatusService implements ChangeBookingStatusUseCase {
    private final BookingRepositoryPort bookings;
    @Override public Booking execute(ChangeBookingStatusCommand command) {
        if (command.targetStatus() == null || !Set.of("CONFIRMED", "PAID", "TICKETED", "CANCELLED", "EXPIRED").contains(command.targetStatus()))
            throw new ApplicationException("Unsupported booking status");
        return bookings.changeStatus(command);
    }
}
