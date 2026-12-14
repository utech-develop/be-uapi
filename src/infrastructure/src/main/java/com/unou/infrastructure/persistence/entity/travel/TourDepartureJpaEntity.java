package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.DepartureStatus;

import java.time.LocalDate;

/**
 * Lịch khởi hành: giá và số chỗ theo từng ngày đi.
 * Giữ chỗ dùng UPDATE có điều kiện seats_held + :guests <= capacity (xem migration);
 * {@code version} là khoá lạc quan.
 */
@Entity
@Table(name = "trv_tour_departure", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_tour_departure", columnNames = {"tour_id", "depart_date"})
})
@Getter
@Setter
@NoArgsConstructor
public class TourDepartureJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @Column(name = "depart_date", nullable = false)
    private LocalDate departDate;

    /** Đồng. */
    @Column(name = "adult_price", nullable = false)
    private Long adultPrice;

    /** Đồng. */
    @Column(name = "child_price")
    private Long childPrice;

    @Column(name = "capacity", nullable = false)
    private Short capacity;

    /** Tăng khi giữ chỗ. */
    @Column(name = "seats_held", nullable = false)
    private Short seatsHeld = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private DepartureStatus status = DepartureStatus.OPEN;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version = 0;
}
