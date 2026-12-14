package com.unou.application.port.in;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.dto.result.TravelResults.BookingResult;

public interface ChangeBookingStatusUseCase { BookingResult execute(ChangeBookingStatusCommand command); }
