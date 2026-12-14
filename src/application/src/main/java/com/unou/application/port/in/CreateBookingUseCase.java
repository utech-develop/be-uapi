package com.unou.application.port.in;

import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.domain.model.travel.Booking;

public interface CreateBookingUseCase { Booking execute(CreateBookingCommand command); }
