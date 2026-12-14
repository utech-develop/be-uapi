package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.Gender;
import com.unou.infrastructure.persistence.entity.travel.enums.TicketStatus;

import java.time.Instant;
import java.time.LocalDate;

/** Người tham gia và vé QR. */
@Entity
@Table(name = "trv_event_participant", indexes = {
        @Index(name = "ix_trv_event_participant_event", columnList = "event_id, full_name"),
        @Index(name = "ix_trv_event_participant_phone", columnList = "phone")
})
@Getter
@Setter
@NoArgsConstructor
public class EventParticipantJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    /** Nếu đến từ giữ chỗ. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private BookingJpaEntity booking;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    /** CCCD. */
    @Column(name = "id_number", length = 20)
    private String idNumber;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 6)
    private Gender gender;

    /** Nội dung mã QR. */
    @Column(name = "ticket_code", nullable = false, unique = true, length = 40)
    private String ticketCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_status", nullable = false, length = 10)
    private TicketStatus ticketStatus = TicketStatus.NOT_SENT;

    @Column(name = "ticket_sent_at")
    private Instant ticketSentAt;
}
