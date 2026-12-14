package com.unou.application.usecase.travel;

import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.CreateBookingUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.domain.model.travel.Booking;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateBookingService implements CreateBookingUseCase {
    private final BookingRepositoryPort bookings;
    @Override public Booking execute(CreateBookingCommand command) {
        if (command.adults() < 1 || command.children() < 0) throw new ApplicationException("At least one adult is required and children cannot be negative");
        if (command.contactName() == null || command.contactName().isBlank() || command.contactPhone() == null || command.contactPhone().isBlank())
            throw new ApplicationException("Contact name and phone are required");
        return bookings.create(command);
    }
}
