package com.unou.application.port.out;

import com.unou.application.dto.command.ChangeEventTaskStatusCommand;
import com.unou.application.dto.command.CreateEventTaskCommand;
import com.unou.application.dto.result.EventTaskResult;
import java.util.List;

public interface EventTaskPort {
    EventTaskResult create(CreateEventTaskCommand command);
    EventTaskResult changeStatus(ChangeEventTaskStatusCommand command);
    List<EventTaskResult> list(Long eventId);
}
