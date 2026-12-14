package com.unou.application.port.in;

import com.unou.domain.model.travel.Booking;
import java.util.List;

public interface ListMyTripsUseCase { List<Booking> execute(Long userId); }
