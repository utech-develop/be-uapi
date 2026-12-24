package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Ảnh tour. */
@Entity
@Table(name = "trv_tour_image", indexes = {
        @Index(name = "ix_trv_tour_image_tour", columnList = "tour_id, sort_order")
})
@Getter
@Setter
@NoArgsConstructor
public class TourImageJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "file_id")
    private Long fileId;

    @Column(name = "alt", length = 250)
    private String alt;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder = 0;
}
