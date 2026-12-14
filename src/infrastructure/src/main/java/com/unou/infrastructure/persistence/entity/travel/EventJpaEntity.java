package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.EventKind;
import com.unou.infrastructure.persistence.entity.travel.enums.EventStatus;

import java.time.Instant;

/** Sự kiện hoặc đoàn tour; của công ty hoặc của tài khoản cá nhân. */
@Entity
@Table(name = "trv_event", indexes = {
        @Index(name = "ix_trv_event_company_start", columnList = "company_id, start_at"),
        @Index(name = "ix_trv_event_owner", columnList = "owner_user_id, start_at")
})
@Getter
@Setter
@NoArgsConstructor
public class EventJpaEntity extends AuditableJpaEntity {

    /** org_company(id); trống nếu là tài khoản cá nhân. */
    @Column(name = "company_id")
    private Long companyId;

    /** sys_user(id): chủ sự kiện. */
    @Column(name = "owner_user_id", nullable = false)
    private Long ownerUserId;

    /** Mã ngắn, dùng trong đường dẫn. */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 250)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 10)
    private EventKind kind = EventKind.TOUR;

    /** Nếu tạo từ lịch khởi hành. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_id")
    private TourDepartureJpaEntity departure;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    /** Nơi tập trung. */
    @Column(name = "meeting_point", length = 300)
    private String meetingPoint;

    @Column(name = "contact_name", length = 120)
    private String contactName;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private EventStatus status = EventStatus.DRAFT;
}
