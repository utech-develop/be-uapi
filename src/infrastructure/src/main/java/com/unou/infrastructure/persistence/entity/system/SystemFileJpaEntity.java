package com.unou.infrastructure.persistence.entity.system;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.system.enums.FileVisibility;
import com.unou.infrastructure.persistence.entity.system.enums.SystemFilePurpose;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name="sys_file", uniqueConstraints=@UniqueConstraint(name="uq_sys_file_object", columnNames={"bucket","object_key"}), indexes=@Index(name="ix_sys_file_company", columnList="company_id, created_at"))
@Getter @Setter @NoArgsConstructor
public class SystemFileJpaEntity extends AuditableJpaEntity {
    @Column(name="company_id") private Long companyId;
    @Column(name="storage", nullable=false, length=10) private String storage = "S3";
    @Column(name="bucket", nullable=false, length=100) private String bucket;
    @Column(name="object_key", nullable=false, length=500) private String objectKey;
    @Column(name="file_name", nullable=false, length=250) private String fileName;
    @Column(name="mime_type", nullable=false, length=100) private String mimeType;
    @Column(name="size_bytes", nullable=false) private long sizeBytes;
    @Column(name="checksum", length=64) private String checksum;
    @Enumerated(EnumType.STRING) @Column(name="purpose", nullable=false, length=12) private SystemFilePurpose purpose;
    @Enumerated(EnumType.STRING) @Column(name="visibility", nullable=false, length=8) private FileVisibility visibility = FileVisibility.PRIVATE;
}
