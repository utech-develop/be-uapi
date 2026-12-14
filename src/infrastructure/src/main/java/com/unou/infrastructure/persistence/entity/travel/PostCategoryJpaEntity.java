package com.unou.infrastructure.persistence.entity.travel;

import com.unou.infrastructure.persistence.entity.AuditableJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Chủ đề cẩm nang: Mùa đẹp, Ẩm thực, Kinh nghiệm… */
@Entity
@Table(name = "trv_post_category")
@Getter
@Setter
@NoArgsConstructor
public class PostCategoryJpaEntity extends AuditableJpaEntity {

    @Column(name = "slug", nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}
