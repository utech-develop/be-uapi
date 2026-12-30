package com.unou.application.port.out;

import com.unou.application.dto.command.ChangeBookingStatusCommand;
import com.unou.application.dto.command.CreateBookingCommand;
import com.unou.domain.model.travel.Booking;
import java.util.Optional;
import java.util.List;
import com.unou.application.dto.result.TravelResults.CompanyBookingResult;
import com.unou.application.dto.command.TicketBookingCommand;

public interface BookingRepositoryPort {
    Booking create(CreateBookingCommand command);
    Optional<Booking> findByCodeAndPhone(String code, String phone);
    Booking changeStatus(ChangeBookingStatusCommand command);
    List<Booking> findByUserId(Long userId);
    List<CompanyBookingResult> findByCompanyId(Long companyId);
    Booking ticket(TicketBookingCommand command);
}
