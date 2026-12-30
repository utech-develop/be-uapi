package com.unou.application.usecase.travel;

import com.unou.application.dto.command.TicketBookingCommand;
import com.unou.application.dto.result.TravelResults.BookingResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.mapper.TravelResultMapper;
import com.unou.application.port.in.TicketBookingUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TicketBookingService implements TicketBookingUseCase {
    private final BookingRepositoryPort bookings;
    @Override public BookingResult execute(TicketBookingCommand command) {
        if (command.code() == null || command.phone() == null || command.actorUserId() == null)
            throw new ApplicationException("Booking code, phone and actor are required");
        return TravelResultMapper.toResult(bookings.ticket(command));
    }
}
