package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListCompanyBookingsUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.application.dto.result.TravelResults.CompanyBookingResult;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListCompanyBookingsService implements ListCompanyBookingsUseCase {
    private final BookingRepositoryPort bookings;
    @Override public List<CompanyBookingResult> execute(Long companyId) { return bookings.findByCompanyId(companyId); }
}
