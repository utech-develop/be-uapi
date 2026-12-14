package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

/** Điểm dừng theo giờ trong một ngày. */
@Entity
@Table(name = "trv_tour_stop", indexes = {
        @Index(name = "ix_trv_tour_stop_day", columnList = "tour_day_id, sort_order")
})
@Getter
@Setter
@NoArgsConstructor
public class TourStopJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_day_id", nullable = false)
    private TourDayJpaEntity tourDay;

    @Column(name = "at_time")
    private LocalTime atTime;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder = 0;
}
