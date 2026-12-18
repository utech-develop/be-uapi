package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_notification_template", uniqueConstraints=@UniqueConstraint(name="uq_sys_notification_template", columnNames={"code","channel"}))
@Getter @Setter @NoArgsConstructor
public class NotificationTemplateJpaEntity extends AuditableJpaEntity {
    @Column(name="code", nullable=false, length=60) private String code;
    @Enumerated(EnumType.STRING) @Column(name="channel", nullable=false, length=6) private NotificationChannel channel;
    @Column(name="title", length=200) private String title;
    @Column(name="body", nullable=false, columnDefinition="text") private String body;
    @Column(name="is_active", nullable=false) private boolean active = true;
}
