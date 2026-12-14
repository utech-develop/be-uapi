package com.unou.application.port.in;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.domain.model.travel.TravelEvent;

public interface CreateEventUseCase { TravelEvent execute(CreateEventCommand command); }
