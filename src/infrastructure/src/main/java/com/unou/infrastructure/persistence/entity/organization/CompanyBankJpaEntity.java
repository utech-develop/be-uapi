package com.unou.infrastructure.persistence.entity.organization;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="org_company_bank", uniqueConstraints=@UniqueConstraint(name="org_company_bank_company_id_bank_code_account_no_key", columnNames={"company_id","bank_code","account_no"}))
@Getter @Setter @NoArgsConstructor
public class CompanyBankJpaEntity extends AuditableJpaEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="company_id", nullable=false) private CompanyJpaEntity company;
    @Column(name="bank_code", nullable=false, length=20) private String bankCode;
    @Column(name="account_no", nullable=false, length=30) private String accountNo;
    @Column(name="account_name", nullable=false, length=200) private String accountName;
    @Column(name="branch", length=200) private String branch;
    @Column(name="is_default", nullable=false) private Boolean isDefault = false;
}
