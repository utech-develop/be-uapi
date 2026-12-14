package com.unou.application.port.in;

import com.unou.application.dto.command.CreateEventCommand;
import com.unou.application.dto.result.TravelResults.EventResult;

public interface CreateEventUseCase { EventResult execute(CreateEventCommand command); }
