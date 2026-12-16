package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.TimesheetMark;
import com.unou.infrastructure.persistence.entity.organization.enums.TimesheetSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Bảng công: một dòng cho một nhân viên một ngày. */
@Entity
@Table(name = "org_timesheet", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_timesheet_employee_date", columnNames = {"employee_id", "work_date"})
}, indexes = {
        @Index(name = "ix_org_timesheet_company_date", columnList = "company_id, work_date")
})
@Getter
@Setter
@NoArgsConstructor
public class TimesheetJpaEntity extends AuditableJpaEntity {

    /** Lưu sẵn để lọc. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeJpaEntity employee;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "check_in_at")
    private Instant checkInAt;

    @Column(name = "check_out_at")
    private Instant checkOutAt;

    /** X đủ công, H nửa công, M đi muộn, T đi tour, P nghỉ phép, V vắng. */
    @Enumerated(EnumType.STRING)
    @Column(name = "mark", nullable = false, length = 1, columnDefinition = "char(1)")
    private TimesheetMark mark;

    /** Số công tính được. */
    @Column(name = "work_units", nullable = false, precision = 3, scale = 1)
    private BigDecimal workUnits = BigDecimal.ZERO;

    /** Nguồn dữ liệu. */
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 16)
    private TimesheetSource source = TimesheetSource.APP;

    /** trv_event(id): ngày đi tour. */
    @Column(name = "event_id")
    private Long eventId;

    /** Đơn từ đã duyệt. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leave_request_id")
    private LeaveRequestJpaEntity leaveRequest;

    /** Đã chốt công tháng. */
    @Column(name = "locked", nullable = false)
    private Boolean locked = false;
}
