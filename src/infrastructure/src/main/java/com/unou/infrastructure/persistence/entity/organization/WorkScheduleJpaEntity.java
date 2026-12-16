package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.WorkScheduleKind;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Lịch bận của nhân viên: đi sự kiện, ca trực, việc riêng.
 * Cột sinh {@code period tstzrange} (tìm trùng lịch) do DB tính, không map vào entity;
 * truy vấn trùng lịch dùng native query: {@code period && tstzrange(:start, :end)}.
 */
@Entity
@Table(name = "org_work_schedule", indexes = {
        @Index(name = "ix_org_work_schedule_company", columnList = "company_id, start_at")
})
@Getter
@Setter
@NoArgsConstructor
public class WorkScheduleJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeJpaEntity employee;

    /** Sự kiện, ca trực, bận, nghỉ. */
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 8)
    private WorkScheduleKind kind;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    /** trv_event(id). */
    @Column(name = "event_id")
    private Long eventId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_request_id")
    private LeaveRequestJpaEntity leaveRequest;
}
