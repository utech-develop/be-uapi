package com.unou.application.port.in;

import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.application.dto.result.TravelResults.BookingResult;

public interface CreateBookingUseCase { BookingResult execute(CreateBookingCommand command); }
