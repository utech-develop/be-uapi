package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tour đi qua những điểm đến nào; đúng một điểm chính
 * (unique index một phần WHERE is_primary do migration tạo).
 */
@Entity
@Table(name = "trv_tour_destination", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_tour_destination", columnNames = {"tour_id", "destination_id"})
}, indexes = {
        @Index(name = "ix_trv_tour_destination_dest", columnList = "destination_id, tour_id")
})
@Getter
@Setter
@NoArgsConstructor
public class TourDestinationJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private DestinationJpaEntity destination;

    @Column(name = "is_primary", nullable = false)
    private Boolean primary = false;
}
