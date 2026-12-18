package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_sms_provider")
@Getter @Setter @NoArgsConstructor
public class SmsProviderJpaEntity extends AuditableJpaEntity {
    @Column(name="code", nullable=false, unique=true, length=30) private String code;
    @Column(name="name", nullable=false, length=120) private String name;
    @Column(name="brandname", length=11) private String brandname;
    @Column(name="api_url", length=300) private String apiUrl;
    @Column(name="secret_ref", length=200) private String secretRef;
    @Column(name="cost_per_sms") private Integer costPerSms;
    @Column(name="priority", nullable=false) private short priority;
    @Column(name="is_active", nullable=false) private boolean active = true;
}
