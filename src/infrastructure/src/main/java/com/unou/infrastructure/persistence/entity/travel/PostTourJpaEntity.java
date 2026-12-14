package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tour gợi ý cuối bài. */
@Entity
@Table(name = "trv_post_tour", uniqueConstraints = {
        @UniqueConstraint(name = "uq_trv_post_tour", columnNames = {"post_id", "tour_id"})
})
@Getter
@Setter
@NoArgsConstructor
public class PostTourJpaEntity extends AuditableJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private PostJpaEntity post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tour_id", nullable = false)
    private TourJpaEntity tour;

    @Column(name = "sort_order", nullable = false)
    private Short sortOrder = 0;
}
