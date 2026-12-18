package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import java.net.InetAddress;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_audit_log", indexes={@Index(name="ix_sys_audit_log_entity", columnList="entity_type, entity_id, created_at"), @Index(name="ix_sys_audit_log_company", columnList="company_id, created_at"), @Index(name="ix_sys_audit_log_actor", columnList="actor_user_id, created_at")})
@Getter @Setter @NoArgsConstructor
public class SystemAuditLogJpaEntity extends AuditableJpaEntity {
    @Column(name="actor_user_id") private Long actorUserId;
    @Column(name="company_id") private Long companyId;
    @Column(name="action", nullable=false, length=20) private String action;
    @Column(name="entity_type", length=60) private String entityType;
    @Column(name="entity_id") private Long entityId;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="before_data", columnDefinition="jsonb") private JsonNode beforeData;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="after_data", columnDefinition="jsonb") private JsonNode afterData;
    @JdbcTypeCode(SqlTypes.INET) @Column(name="ip", columnDefinition="inet") private InetAddress ip;
    @Column(name="user_agent", length=500) private String userAgent;
}
