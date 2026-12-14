package com.unou.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Base cho các bảng nghiệp vụ (trv_, gam_, org_, sys_): khóa {@code bigint identity}
 * và 5 cột chung description, created_by, created_at, updated_by, updated_at.
 * created_by / updated_by tham chiếu sys_user(id), giữ dạng id để không phụ thuộc chéo nhóm.
 */
@Getter
@MappedSuperclass
public abstract class AuditableJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    /** Mô tả, ghi chú nội bộ. */
    @Setter
    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Setter
    @Column(name = "created_by", updatable = false)
    private Long createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Setter
    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Used by persistence mappers when restoring an existing domain identity. */
    public void setId(Long id) { this.id = id; }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (updatedBy == null) updatedBy = createdBy;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
