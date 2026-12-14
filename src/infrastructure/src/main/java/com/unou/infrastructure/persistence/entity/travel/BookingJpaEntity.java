package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.BookingStatus;

import java.time.Instant;

/** Yêu cầu giữ chỗ; giá chốt tại lúc gửi. */
@Entity
@Table(name = "trv_booking", indexes = {
        @Index(name = "ix_trv_booking_company_status", columnList = "company_id, status, created_at DESC"),
        @Index(name = "ix_trv_booking_user", columnList = "user_id, created_at DESC"),
        @Index(name = "ix_trv_booking_lookup", columnList = "code, contact_phone")
})
@Getter
@Setter
@NoArgsConstructor
public class BookingJpaEntity extends AuditableJpaEntity {

    /** UNU-261205-0417. */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departure_id", nullable = false)
    private TourDepartureJpaEntity departure;

    /** Lưu sẵn để lọc. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    /** org_company(id); lưu sẵn để lọc. */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    /** sys_user(id); trống nếu khách không đăng nhập. */
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "contact_name", nullable = false, length = 120)
    private String contactName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    @Column(name = "contact_email", length = 200)
    private String contactEmail;

    @Column(name = "adults", nullable = false)
    private Short adults;

    @Column(name = "children", nullable = false)
    private Short children = 0;

    /** Giá chốt. */
    @Column(name = "adult_price", nullable = false)
    private Long adultPrice;

    /** Giá chốt. */
    @Column(name = "child_price", nullable = false)
    private Long childPrice = 0L;

    /** Tạm tính. */
    @Column(name = "total_amount", nullable = false)
    private Long totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private BookingStatus status = BookingStatus.REQUESTED;

    /** Giữ chỗ 24 giờ sau khi xác nhận. */
    @Column(name = "hold_expires_at")
    private Instant holdExpiresAt;

    /** sys_user(id): nhân viên công ty. */
    @Column(name = "confirmed_by")
    private Long confirmedBy;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    /** Đoàn khách được xếp vào. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private EventJpaEntity event;
}
