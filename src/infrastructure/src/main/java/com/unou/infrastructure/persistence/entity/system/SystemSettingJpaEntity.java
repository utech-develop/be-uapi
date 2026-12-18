package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.SystemSettingGroup;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_setting")
@Getter @Setter @NoArgsConstructor
public class SystemSettingJpaEntity extends AuditableJpaEntity {
    @Column(name="key", nullable=false, unique=true, length=100) private String key;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name="value", nullable=false, columnDefinition="jsonb") private JsonNode value;
    @Enumerated(EnumType.STRING) @Column(name="setting_group", nullable=false, length=12) private SystemSettingGroup settingGroup;
    @Column(name="is_public", nullable=false) private boolean isPublic;
}
