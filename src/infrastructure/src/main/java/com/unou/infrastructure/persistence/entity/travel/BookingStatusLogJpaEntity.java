package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.BookingStatus;

/** Lịch sử đổi trạng thái; vẽ tiến trình 4 bước trên vé. */
@Entity
@Table(name = "trv_booking_status_log", indexes = {
        @Index(name = "ix_trv_booking_status_log_booking", columnList = "booking_id, created_at")
})
@Getter
@Setter
@NoArgsConstructor
public class BookingStatusLogJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private BookingJpaEntity booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 12)
    private BookingStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 12)
    private BookingStatus toStatus;
}
