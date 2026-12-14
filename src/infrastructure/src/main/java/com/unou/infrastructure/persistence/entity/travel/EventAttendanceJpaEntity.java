package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.AttendanceStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.CheckinMethod;

import java.time.Instant;

/** Điểm danh một người ở một điểm dừng. */
@Entity
@Table(name = "trv_event_attendance", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_event_attendance", columnNames = {"stop_id", "participant_id"})
}, indexes = {
        @Index(name = "ix_trv_event_attendance_event", columnList = "event_id, stop_id")
})
@Getter
@Setter
@NoArgsConstructor
public class EventAttendanceJpaEntity extends AuditableJpaEntity {

    /** Lưu sẵn để thống kê. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stop_id", nullable = false)
    private EventStopJpaEntity stop;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private EventParticipantJpaEntity participant;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 8)
    private AttendanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 8)
    private CheckinMethod method;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt = Instant.now();

    /** sys_user(id): người điểm danh. */
    @Column(name = "checked_by", nullable = false)
    private Long checkedBy;
}
