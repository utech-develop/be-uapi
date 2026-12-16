package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.OfficeCheckinMethod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

/** Quy định chấm công, mỗi doanh nghiệp một bộ. */
@Entity
@Table(name = "org_attendance_policy")
@Getter
@Setter
@NoArgsConstructor
public class AttendancePolicyJpaEntity extends AuditableJpaEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, unique = true)
    private CompanyJpaEntity company;

    /** Giờ vào. */
    @Column(name = "work_start", nullable = false)
    private LocalTime workStart = LocalTime.of(8, 0);

    /** Giờ ra. */
    @Column(name = "work_end", nullable = false)
    private LocalTime workEnd = LocalTime.of(17, 30);

    /** Nghỉ trưa (phút). */
    @Column(name = "break_minutes", nullable = false)
    private Short breakMinutes = 90;

    /** Đi muộn trong mức này vẫn tính đủ công. */
    @Column(name = "late_grace_minutes", nullable = false)
    private Short lateGraceMinutes = 10;

    /** Thứ làm việc, 1 = thứ Hai; dạng "1,2,3,4,5,6". */
    @Column(name = "workdays", nullable = false, length = 20)
    private String workdays = "1,2,3,4,5,6";

    /** Số công cho một ngày đi tour. */
    @Column(name = "tour_day_units", nullable = false, precision = 3, scale = 1)
    private BigDecimal tourDayUnits = new BigDecimal("1.0");

    @Enumerated(EnumType.STRING)
    @Column(name = "checkin_method", nullable = false, length = 10)
    private OfficeCheckinMethod checkinMethod = OfficeCheckinMethod.APP_GPS;

    @Column(name = "office_lat", precision = 9, scale = 6)
    private BigDecimal officeLat;

    @Column(name = "office_lng", precision = 9, scale = 6)
    private BigDecimal officeLng;

    /** Bán kính chấm công bằng GPS (mét). */
    @Column(name = "office_radius_m")
    private Integer officeRadiusM = 200;

    /** Phép năm. */
    @Column(name = "annual_leave_days", nullable = false, precision = 4, scale = 1)
    private BigDecimal annualLeaveDays = new BigDecimal("12");
}
