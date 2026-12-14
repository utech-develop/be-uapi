package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Tour do doanh nghiệp đăng, quản trị duyệt trước khi lên cổng.
 * Index GIN trên search_tsv do migration tạo.
 */
@Entity
@Table(name = "trv_tour", indexes = {
        @Index(name = "ix_trv_tour_status_price", columnList = "status, price_from"),
        @Index(name = "ix_trv_tour_status_next_dep", columnList = "status, next_departure"),
        @Index(name = "ix_trv_tour_company", columnList = "company_id")
})
@Getter
@Setter
@NoArgsConstructor
public class TourJpaEntity extends AuditableJpaEntity {

    /** org_company(id). */
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private TourCategoryJpaEntity category;

    @Column(name = "slug", nullable = false, unique = true, length = 160)
    private String slug;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    @Column(name = "duration_days", nullable = false)
    private Short durationDays;

    @Column(name = "duration_nights", nullable = false)
    private Short durationNights = 0;

    /** Hà Nội, TP. HCM… */
    @Column(name = "depart_from", nullable = false, length = 120)
    private String departFrom;

    @Column(name = "transport", length = 200)
    private String transport;

    @Column(name = "cancel_policy", columnDefinition = "text")
    private String cancelPolicy;

    /** Cache: giá thấp nhất còn bán. */
    @Column(name = "price_from")
    private Long priceFrom;

    /** Cache: ngày đi gần nhất còn chỗ. */
    @Column(name = "next_departure")
    private LocalDate nextDeparture;

    /** Tìm từ khoá bỏ dấu; do trigger trong DB tính, ứng dụng chỉ đọc. */
    @Column(name = "search_tsv", columnDefinition = "tsvector", insertable = false, updatable = false)
    private String searchTsv;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private TourStatus status = TourStatus.DRAFT;

    /** sys_user(id): quản trị duyệt. */
    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    /** Lý do từ chối. */
    @Column(name = "review_note", length = 500)
    private String reviewNote;

    @Column(name = "published_at")
    private Instant publishedAt;
}
