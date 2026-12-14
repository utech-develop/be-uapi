package com.unou.application.port.out;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.domain.model.travel.Booking;
import java.util.Optional;
import java.util.List;

public interface BookingRepositoryPort {
    Booking create(CreateBookingCommand command);
    Optional<Booking> findByCodeAndPhone(String code, String phone);
    Booking changeStatus(ChangeBookingStatusCommand command);
    List<Booking> findByUserId(Long userId);
}
