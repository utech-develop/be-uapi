package com.unou.application.port.in;

import com.unou.application.dto.command.ScheduleEventReminderCommand;
import com.unou.application.dto.result.EventReminderResult;
import java.util.List;

public interface ManageEventRemindersUseCase {
    EventReminderResult schedule(ScheduleEventReminderCommand command);
    EventReminderResult cancel(Long eventId, Long reminderId, Long actorUserId);
    List<EventReminderResult> list(Long eventId);
}
