package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Lịch trình theo ngày. */
@Entity
@Table(name = "trv_tour_day", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_tour_day", columnNames = {"tour_id", "day_no"})
})
@Getter
@Setter
@NoArgsConstructor
public class TourDayJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @Column(name = "day_no", nullable = false)
    private Short dayNo;

    @Column(name = "title", nullable = false, length = 200)
    private String title;
}
