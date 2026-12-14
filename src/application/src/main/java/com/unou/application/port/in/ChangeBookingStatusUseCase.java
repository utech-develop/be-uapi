package com.unou.application.port.in;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.domain.model.travel.Booking;

public interface ChangeBookingStatusUseCase { Booking execute(ChangeBookingStatusCommand command); }
