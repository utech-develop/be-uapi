package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.port.in.OrganizationEventUseCase;

import com.unou.application.dto.command.ChangeEventTaskStatusCommand;
import com.unou.application.dto.command.CreateEventTaskCommand;
import com.unou.application.dto.result.EventTaskResult;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.EventTaskPort;
import com.unou.infrastructure.persistence.entity.travel.EventJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.EventTaskJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.EventTaskStatus;
import com.unou.infrastructure.persistence.repository.travel.EventJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventPhaseJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.EventTaskJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EventTaskPersistenceAdapter implements EventTaskPort {
    private final OrganizationEventUseCase organization;
    private final EventTaskJpaRepository tasks;
    private final EventJpaRepository events;
    private final EventPhaseJpaRepository phases;

    @Override @Transactional
    public EventTaskResult create(CreateEventTaskCommand c) {
        var event = events.findById(c.eventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        schedule(event, c.assigneeId());
        EventTaskJpaEntity task = new EventTaskJpaEntity(); task.setEvent(event);
        if (c.phaseId() != null) task.setPhase(phases.findByIdAndEvent_Id(c.phaseId(), c.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event phase not found")));
        task.setTitle(c.title().trim()); task.setAssigneeId(c.assigneeId()); task.setDueAt(c.dueAt());
        task.setDescription(c.description()); task.setStatus(EventTaskStatus.TODO);
        task.setCreatedBy(c.actorUserId()); task.setUpdatedBy(c.actorUserId());
        return toResult(tasks.save(task));
    }
    @Override @Transactional
    public EventTaskResult changeStatus(ChangeEventTaskStatusCommand c) {
        EventTaskJpaEntity task = tasks.findByIdAndEvent_Id(c.taskId(), c.eventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event task not found"));
        EventTaskStatus status = EventTaskStatus.valueOf(c.status());
        if (task.getStatus() == EventTaskStatus.DONE && status != EventTaskStatus.DONE) {
            schedule(task.getEvent(), task.getAssigneeId());
        }
        task.setStatus(status); task.setDoneAt(status == EventTaskStatus.DONE ? Instant.now() : null); task.setUpdatedBy(c.actorUserId());
        return toResult(tasks.save(task));
    }
    @Override @Transactional(readOnly = true)
    public List<EventTaskResult> list(Long eventId) {
        if (!events.existsById(eventId)) throw new ResourceNotFoundException("Event not found");
        return tasks.findByEvent_IdOrderByDueAtAsc(eventId).stream().map(this::toResult).toList();
    }
    private void schedule(EventJpaEntity event, Long employeeId) {
        organization.schedule(event.getCompanyId(), employeeId, event.getId(), event.getName(),
                event.getStartAt(), event.getEndAt());
    }

    private EventTaskResult toResult(EventTaskJpaEntity t) {
        return new EventTaskResult(t.getId(), t.getEvent().getId(), t.getPhase() == null ? null : t.getPhase().getId(), t.getTitle(),
                t.getAssigneeId(), t.getDueAt(), t.getStatus().name(), t.getDoneAt());
    }
}
