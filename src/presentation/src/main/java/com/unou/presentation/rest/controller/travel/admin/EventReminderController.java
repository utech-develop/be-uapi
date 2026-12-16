package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.ScheduleEventReminderCommand;
import com.unou.application.dto.result.EventReminderResult;
import com.unou.application.port.in.ManageEventRemindersUseCase;
import com.unou.presentation.rest.request.travel.ScheduleEventReminderRequest;
import com.unou.presentation.rest.response.travel.EventReminderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/events/{eventId}/reminders")
@RequiredArgsConstructor
public class EventReminderController {
    private final ManageEventRemindersUseCase reminders;
    @Operation(summary = "Lên lịch nhắc sự kiện")
    @PostMapping public EventReminderResponse schedule(@PathVariable Long eventId, @Valid @RequestBody ScheduleEventReminderRequest r) {
        return toResponse(reminders.schedule(new ScheduleEventReminderCommand(eventId, r.stopId(), r.target().toUpperCase(),
                r.channel().toUpperCase(), r.offsetMinutes(), r.scheduledAt(), r.message(), r.actorUserId())));
    }
    @Operation(summary = "Xem lịch nhắc sự kiện")
    @GetMapping public List<EventReminderResponse> list(@PathVariable Long eventId) { return reminders.list(eventId).stream().map(this::toResponse).toList(); }
    @Operation(summary = "Hủy lịch nhắc")
    @PatchMapping("/{reminderId}/cancel") public EventReminderResponse cancel(@PathVariable Long eventId, @PathVariable Long reminderId,
            @RequestParam(required = false) Long actorUserId) { return toResponse(reminders.cancel(eventId, reminderId, actorUserId)); }
    private EventReminderResponse toResponse(EventReminderResult r) {
        return new EventReminderResponse(r.id(), r.eventId(), r.stopId(), r.target(), r.channel(), r.offsetMinutes(),
                r.scheduledAt(), r.message(), r.status(), r.sentAt());
    }
}

