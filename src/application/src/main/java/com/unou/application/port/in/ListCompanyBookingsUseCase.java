package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.CompanyBookingResult;
import java.util.List;

public interface ListCompanyBookingsUseCase { List<CompanyBookingResult> execute(Long companyId); }
