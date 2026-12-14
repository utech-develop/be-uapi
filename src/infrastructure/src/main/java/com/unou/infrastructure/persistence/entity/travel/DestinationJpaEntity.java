package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;
import com.unou.infrastructure.persistence.entity.travel.enums.Region;

/** Điểm đến (Hạ Long, Sa Pa…); cũng là địa điểm mở khoá của nhóm Khám phá. */
@Entity
@Table(name = "trv_destination")
@Getter
@Setter
@NoArgsConstructor
public class DestinationJpaEntity extends AuditableJpaEntity {

    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "region", nullable = false, length = 8)
    private Region region;

    @Column(name = "province", length = 120)
    private String province;

    /** Giới thiệu hiển thị trên cổng. */
    @Column(name = "intro", columnDefinition = "text")
    private String intro;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private PublishStatus status = PublishStatus.DRAFT;
}
