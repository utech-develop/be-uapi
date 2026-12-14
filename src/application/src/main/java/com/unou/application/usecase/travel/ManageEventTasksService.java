package com.unou.application.usecase.travel;

import com.unou.application.dto.command.ChangeEventTaskStatusCommand;
import com.unou.application.dto.command.CreateEventTaskCommand;
import com.unou.application.dto.result.EventTaskResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ManageEventTasksUseCase;
import com.unou.application.port.out.EventTaskPort;
import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class ManageEventTasksService implements ManageEventTasksUseCase {
    private final EventTaskPort tasks;
    @Override public EventTaskResult create(CreateEventTaskCommand c) {
        if (c.title() == null || c.title().isBlank()) throw new ApplicationException("Task title is required");
        return tasks.create(c);
    }
    @Override public EventTaskResult changeStatus(ChangeEventTaskStatusCommand c) {
        if (!Set.of("TODO", "DOING", "DONE").contains(c.status())) throw new ApplicationException("Invalid task status");
        return tasks.changeStatus(c);
    }
    @Override public List<EventTaskResult> list(Long eventId) { return tasks.list(eventId); }
}
