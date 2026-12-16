package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.organization.enums.CompanyRole;
import com.unou.infrastructure.persistence.entity.organization.enums.EmployeeStatus;
import com.unou.infrastructure.persistence.entity.organization.enums.Gender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Nhân viên của doanh nghiệp; nối với tài khoản sys_user khi nhận lời mời. */
@Entity
@Table(name = "org_employee", uniqueConstraints = {
        @UniqueConstraint(name = "uq_org_employee_code", columnNames = {"company_id", "code"}),
        @UniqueConstraint(name = "uq_org_employee_user", columnNames = {"company_id", "user_id"})
}, indexes = {
        @Index(name = "ix_org_employee_company_status", columnList = "company_id, status"),
        @Index(name = "ix_org_employee_phone", columnList = "phone")
})
@Getter
@Setter
@NoArgsConstructor
public class EmployeeJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyJpaEntity company;

    /** sys_user(id); trống khi chưa nhận lời mời. */
    @Column(name = "user_id")
    private Long userId;

    /** Mã nhân viên. */
    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 200)
    private String email;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 6)
    private Gender gender;

    /** CCCD. */
    @Column(name = "id_number", length = 20)
    private String idNumber;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private DepartmentJpaEntity department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private PositionJpaEntity position;

    /** Chủ tài khoản, quản lý, điều hành, hướng dẫn viên. */
    @Enumerated(EnumType.STRING)
    @Column(name = "access_role", nullable = false, length = 10)
    private CompanyRole accessRole = CompanyRole.GUIDE;

    @Column(name = "joined_date")
    private LocalDate joinedDate;

    @Column(name = "left_date")
    private LocalDate leftDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private EmployeeStatus status = EmployeeStatus.INVITED;
}
