package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationCategory;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationChannel;
import com.unou.infrastructure.persistence.entity.system.enums.NotificationStatus;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_notification", indexes=@Index(name="ix_sys_notification_ref", columnList="ref_type, ref_id"))
@Getter @Setter @NoArgsConstructor
public class NotificationJpaEntity extends AuditableJpaEntity {
    @Column(name="user_id") private Long userId;
    @Column(name="phone", length=20) private String phone;
    @Column(name="email", length=200) private String email;
    @Column(name="company_id") private Long companyId;
    @Enumerated(EnumType.STRING) @Column(name="channel", nullable=false, length=6) private NotificationChannel channel;
    @Enumerated(EnumType.STRING) @Column(name="category", nullable=false, length=10) private NotificationCategory category;
    @Column(name="template_id") private Long templateId;
    @Column(name="title", length=200) private String title;
    @Column(name="body", nullable=false, columnDefinition="text") private String body;
    @Column(name="link_url", length=500) private String linkUrl;
    @Column(name="ref_type", length=40) private String refType;
    @Column(name="ref_id") private Long refId;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false, length=10) private NotificationStatus status = NotificationStatus.QUEUED;
    @Column(name="scheduled_at", nullable=false) private Instant scheduledAt;
    @Column(name="sent_at") private Instant sentAt;
    @Column(name="read_at") private Instant readAt;
    @Column(name="attempts", nullable=false) private short attempts;
    @Column(name="error", length=500) private String error;
    @Column(name="provider_id") private Long providerId;
    @Column(name="provider_msg_id", length=100) private String providerMessageId;
    @Column(name="sms_segments") private Short smsSegments;
}
