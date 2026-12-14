package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderChannel;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.ReminderTarget;

import java.time.Instant;

/**
 * Lịch nhắc tự động; khi đến giờ đẩy vào hàng đợi sys_notification.
 * Index một phần WHERE status = 'SCHEDULED' do migration tạo.
 */
@Entity
@Table(name = "trv_event_reminder")
@Getter
@Setter
@NoArgsConstructor
public class EventReminderJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    /** Trống = cả sự kiện. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stop_id")
    private EventStopJpaEntity stop;

    @Enumerated(EnumType.STRING)
    @Column(name = "target", nullable = false, length = 12)
    private ReminderTarget target = ReminderTarget.ALL;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 6)
    private ReminderChannel channel = ReminderChannel.SMS;

    /** Số phút trước giờ tập trung. */
    @Column(name = "offset_minutes")
    private Integer offsetMinutes;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    /** Nội dung tin. */
    @Column(name = "message", nullable = false, length = 640)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private ReminderStatus status = ReminderStatus.SCHEDULED;

    @Column(name = "sent_at")
    private Instant sentAt;
}
