package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.PostCategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostCategoryJpaRepository extends JpaRepository<PostCategoryJpaEntity, Long> {
    java.util.List<PostCategoryJpaEntity> findAllByOrderBySortOrderAscNameAsc();
}
