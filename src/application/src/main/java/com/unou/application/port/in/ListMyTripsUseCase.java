package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.BookingResult;
import java.util.List;

public interface ListMyTripsUseCase { List<BookingResult> execute(Long userId); }
