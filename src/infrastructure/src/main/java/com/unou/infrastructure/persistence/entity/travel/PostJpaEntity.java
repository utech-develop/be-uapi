package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;

import java.time.Instant;

/** Bài cẩm nang; người viết là created_by. */
@Entity
@Table(name = "trv_post", indexes = {
        @Index(name = "ix_trv_post_list", columnList = "status, published_at DESC")
})
@Getter
@Setter
@NoArgsConstructor
public class PostJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private PostCategoryJpaEntity category;

    /** Điểm đến bài nói tới. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private DestinationJpaEntity destination;

    @Column(name = "slug", nullable = false, unique = true, length = 160)
    private String slug;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    /** Đoạn mở đầu. */
    @Column(name = "summary", length = 500)
    private String summary;

    @Column(name = "content", nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "reading_minutes")
    private Short readingMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private PublishStatus status = PublishStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;
}
