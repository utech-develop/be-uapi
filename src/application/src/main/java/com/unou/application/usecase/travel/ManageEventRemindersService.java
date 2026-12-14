package com.unou.application.usecase.travel;

import com.unou.application.dto.command.ScheduleEventReminderCommand;
import com.unou.application.dto.result.EventReminderResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ManageEventRemindersUseCase;
import com.unou.application.port.out.EventReminderPort;
import lombok.RequiredArgsConstructor;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class ManageEventRemindersService implements ManageEventRemindersUseCase {
    private final EventReminderPort reminders;
    @Override public EventReminderResult schedule(ScheduleEventReminderCommand c) {
        if (!Set.of("ALL", "NOT_CHECKED").contains(c.target()) || !Set.of("SMS", "APP").contains(c.channel()))
            throw new ApplicationException("Invalid reminder target or channel");
        if (c.scheduledAt() == null || !c.scheduledAt().isAfter(Instant.now())) throw new ApplicationException("Reminder time must be in the future");
        if (c.message() == null || c.message().isBlank() || c.message().length() > 640) throw new ApplicationException("Reminder message is required and limited to 640 characters");
        return reminders.schedule(c);
    }
    @Override public EventReminderResult cancel(Long eventId, Long reminderId, Long actorUserId) { return reminders.cancel(eventId, reminderId, actorUserId); }
    @Override public List<EventReminderResult> list(Long eventId) { return reminders.list(eventId); }
}
