package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Loại tour: Nghỉ dưỡng, Khám phá, Văn hoá, Biển đảo. */
@Entity
@Table(name = "trv_tour_category")
@Getter
@Setter
@NoArgsConstructor
public class TourCategoryJpaEntity extends AuditableJpaEntity {

    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "name", nullable = false, length = 120)
    private String name;
}
