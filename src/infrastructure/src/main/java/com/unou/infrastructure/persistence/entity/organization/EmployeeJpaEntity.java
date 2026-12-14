package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyRole;
import com.unou.infrastructure.persistence.entity.organization.enums.EmployeeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Nhân viên của một doanh nghiệp; gắn với một tài khoản sys_user. */
@Entity
@Table(name = "org_employee", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_employee_user", columnNames = {"company_id", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class EmployeeJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** sys_user(id); trống khi đã mời nhưng chưa nhận lời. */
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_role", nullable = false, length = 10)
    private CompanyRole companyRole = CompanyRole.GUIDE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private EmployeeStatus status = EmployeeStatus.INVITED;
}
