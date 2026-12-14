package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.unou.infrastructure.persistence.entity.travel.enums.InclusionKind;

/** Bao gồm / không bao gồm. */
@Entity
@Table(name = "trv_tour_inclusion", indexes = {
        @Index(name = "ix_trv_tour_inclusion_tour", columnList = "tour_id, kind, sort_order")
})
@Getter
@Setter
@NoArgsConstructor
public class TourInclusionJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 10)
    private InclusionKind kind;

    @Column(name = "content", nullable = false, length = 300)
    private String content;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder = 0;
}
