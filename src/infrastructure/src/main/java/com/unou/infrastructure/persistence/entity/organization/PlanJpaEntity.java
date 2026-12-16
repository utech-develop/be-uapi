package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Gói dịch vụ do quản trị Unou định nghĩa. */
@Entity
@Table(name = "org_plan")
@Getter
@Setter
@NoArgsConstructor
public class PlanJpaEntity extends AuditableJpaEntity {

    /** FREE, BASIC, PRO… */
    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    /** Đồng, chưa VAT. */
    @Column(name = "price_month", nullable = false)
    private Long priceMonth = 0L;

    /** Đồng, chưa VAT. */
    @Column(name = "price_year", nullable = false)
    private Long priceYear = 0L;

    /** Trống = không giới hạn. */
    @Column(name = "max_employees")
    private Integer maxEmployees;

    @Column(name = "max_active_events")
    private Integer maxActiveEvents;

    @Column(name = "max_participants_per_event")
    private Integer maxParticipantsPerEvent;

    /** SMS tặng mỗi tháng. */
    @Column(name = "sms_per_month", nullable = false)
    private Integer smsPerMonth = 0;

    /** Cờ tính năng (jsonb): hr, stats, booking… */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "features", nullable = false, columnDefinition = "jsonb")
    private String features = "{}";

    /** Hiện trên bảng giá. */
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
