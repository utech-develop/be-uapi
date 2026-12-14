package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.ScheduleEventReminderCommand;
import com.unou.application.dto.result.EventReminderResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.EventReminderPort;
import com.unou.infrastructure.persistence.entity.travel.EventReminderJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderChannel;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderTarget;
import com.unou.infrastructure.persistence.repository.travel.EventJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventReminderJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventStopJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EventReminderPersistenceAdapter implements EventReminderPort {
    private final EventReminderJpaRepository reminders;
    private final EventJpaRepository events;
    private final EventStopJpaRepository stops;
    @Override @Transactional
    public EventReminderResult schedule(ScheduleEventReminderCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        EventReminderJpaEntity r = new EventReminderJpaEntity(); r.setEvent(event);
        if (c.stopId() != null) r.setStop(stops.findByIdAndEvent_Id(c.stopId(), c.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event stop not found")));
        r.setTarget(ReminderTarget.valueOf(c.target())); r.setChannel(ReminderChannel.valueOf(c.channel()));
        r.setOffsetMinutes(c.offsetMinutes()); r.setScheduledAt(c.scheduledAt()); r.setMessage(c.message().trim());
        r.setStatus(ReminderStatus.SCHEDULED); r.setCreatedBy(c.actorUserId()); r.setUpdatedBy(c.actorUserId());
        return toResult(reminders.save(r));
    }
    @Override @Transactional
    public EventReminderResult cancel(Long eventId, Long reminderId, Long actorUserId) {
        EventReminderJpaEntity r = reminders.findByIdAndEvent_Id(reminderId, eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found"));
        if (r.getStatus() != ReminderStatus.SCHEDULED) throw new ApplicationException("Only scheduled reminders can be cancelled");
        r.setStatus(ReminderStatus.CANCELLED); r.setUpdatedBy(actorUserId);
        return toResult(reminders.save(r));
    }
    @Override @Transactional(readOnly = true)
    public List<EventReminderResult> list(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return reminders.findByEvent_IdOrderByScheduledAtAsc(eventId).stream().map(this::toResult).toList();
    }
    private EventReminderResult toResult(EventReminderJpaEntity r) {
        return new EventReminderResult(r.getId(), r.getEvent().getId(), r.getStop() == null ? null : r.getStop().getId(),
                r.getTarget().name(), r.getChannel().name(), r.getOffsetMinutes(), r.getScheduledAt(), r.getMessage(), r.getStatus().name(), r.getSentAt());
    }
}
