package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Điểm dừng trong lịch trình sự kiện; nơi điểm danh.
 * UNIQUE (event_id, sort_order) là DEFERRABLE INITIALLY DEFERRED, do migration tạo.
 */
@Entity
@Table(name = "trv_event_stop")
@Getter
@Setter
@NoArgsConstructor
public class EventStopJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "address", length = 300)
    private String address;

    @Column(name = "lat", precision = 9, scale = 6)
    private BigDecimal lat;

    @Column(name = "lng", precision = 9, scale = 6)
    private BigDecimal lng;

    /** Giờ tập trung. */
    @Column(name = "gather_at")
    private Instant gatherAt;

    @Column(name = "start_at")
    private Instant startAt;

    @Column(name = "end_at")
    private Instant endAt;

    /** Có điểm danh ở điểm này. */
    @Column(name = "requires_checkin", nullable = false)
    private Boolean requiresCheckin = true;
}
