package com.unou.application.port.in;

import com.unou.application.dto.command.TicketBookingCommand;
import com.unou.application.dto.result.TravelResults.BookingResult;

public interface TicketBookingUseCase { BookingResult execute(TicketBookingCommand command); }
