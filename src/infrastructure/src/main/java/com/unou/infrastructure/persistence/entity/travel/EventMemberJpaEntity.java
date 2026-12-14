package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Người trong ban tổ chức: hướng dẫn viên, điều hành… */
@Entity
@Table(name = "trv_event_member", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_event_member", columnNames = {"event_id", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class EventMemberJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private EventJpaEntity event;

    /** sys_user(id). */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** org_employee(id); trống nếu sự kiện cá nhân. */
    @Column(name = "employee_id")
    private Long employeeId;

    /** org_event_role(id): vai trò trong sự kiện. */
    @Column(name = "role_id")
    private Long roleId;
}
