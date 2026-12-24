package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.TourStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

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
    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private TourCategoryJpaEntity category;

    @Column(name = "slug", nullable = false, unique = true, length = 160)
    private String slug;
    @Column(name = "title", nullable = false, length = 250)
    private String title;
    @Column(name = "code", length = 20)
    private String code;
    @Column(name = "summary", length = 200)
    private String summary;
    @Column(name = "meeting_point", length = 300)
    private String meetingPoint;
    @Column(name = "sale_mode", nullable = false, length = 8)
    private String saleMode = "JOIN";
    @Column(name = "private_min_pax")
    private Short privateMinPax;
    @Column(name = "private_ref_price")
    private Long privateRefPrice;
    @Column(name = "duration_days", nullable = false)
    private Short durationDays;
    @Column(name = "duration_nights", nullable = false)
    private Short durationNights = 0;
    @Column(name = "depart_from", nullable = false, length = 120)
    private String departFrom;
    @Column(name = "transport", length = 200)
    private String transport;
    @Column(name = "cancel_policy", columnDefinition = "text")
    private String cancelPolicy;
    @Column(name = "price_from")
    private Long priceFrom;
    @Column(name = "next_departure")
    private LocalDate nextDeparture;
    @Column(name = "search_tsv", columnDefinition = "tsvector", insertable = false, updatable = false)
    private String searchTsv;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 12)
    private TourStatus status = TourStatus.DRAFT;
    @Column(name = "published_at")
    private Instant publishedAt;
    @Column(name = "hidden_at")
    private Instant hiddenAt;
}
