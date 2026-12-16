package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.ChangeEventTaskStatusCommand;
import com.unou.application.dto.command.CreateEventTaskCommand;
import com.unou.application.dto.result.EventTaskResult;
import com.unou.application.port.in.ManageEventTasksUseCase;
import com.unou.presentation.rest.request.travel.ChangeEventTaskStatusRequest;
import com.unou.presentation.rest.request.travel.CreateEventTaskRequest;
import com.unou.presentation.rest.response.travel.EventTaskResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/events/{eventId}/tasks")
@RequiredArgsConstructor
public class EventTaskController {
    private final ManageEventTasksUseCase tasks;
    @Operation(summary = "Giao công việc sự kiện")
    @PostMapping public EventTaskResponse create(@PathVariable Long eventId, @Valid @RequestBody CreateEventTaskRequest r) {
        return toResponse(tasks.create(new CreateEventTaskCommand(eventId, r.phaseId(), r.title(), r.assigneeId(), r.dueAt(), r.description(), r.actorUserId())));
    }
    @Operation(summary = "Xem công việc sự kiện")
    @GetMapping public List<EventTaskResponse> list(@PathVariable Long eventId) { return tasks.list(eventId).stream().map(this::toResponse).toList(); }
    @Operation(summary = "Cập nhật trạng thái công việc")
    @PatchMapping("/{taskId}/status") public EventTaskResponse status(@PathVariable Long eventId, @PathVariable Long taskId,
            @Valid @RequestBody ChangeEventTaskStatusRequest r) {
        return toResponse(tasks.changeStatus(new ChangeEventTaskStatusCommand(eventId, taskId, r.status(), r.actorUserId())));
    }
    private EventTaskResponse toResponse(EventTaskResult r) {
        return new EventTaskResponse(r.id(), r.eventId(), r.phaseId(), r.title(), r.assigneeId(), r.dueAt(), r.status(), r.doneAt());
    }
}

