package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.EventTaskStatus;

import java.time.Instant;

/** Hạng mục việc, giao cho một nhân viên. */
@Entity
@Table(name = "trv_event_task", indexes = {
        @Index(name = "ix_trv_event_task_assignee", columnList = "assignee_id, status, due_at")
})
@Getter
@Setter
@NoArgsConstructor
public class EventTaskJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phase_id")
    private EventPhaseJpaEntity phase;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    /** org_employee(id): người phụ trách. */
    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(name = "due_at")
    private Instant dueAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private EventTaskStatus status = EventTaskStatus.TODO;

    @Column(name = "done_at")
    private Instant doneAt;
}
