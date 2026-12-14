package com.unou.infrastructure.persistence.repository.travel;

import com.unou.infrastructure.persistence.entity.travel.PostJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PostJpaRepository extends JpaRepository<PostJpaEntity, Long> {
    @Query("select p from PostJpaEntity p where p.status = :published " +
            "and (:categorySlug is null or p.category.slug = :categorySlug) " +
            "and (:keyword is null or lower(p.title) like lower(concat('%', cast(:keyword as string), '%')) or lower(p.summary) like lower(concat('%', cast(:keyword as string), '%'))) " +
            "order by p.publishedAt desc")
    List<PostJpaEntity> listPublished(@Param("published") PublishStatus published,
            @Param("categorySlug") String categorySlug, @Param("keyword") String keyword);
    Optional<PostJpaEntity> findBySlugAndStatus(String slug, PublishStatus status);
}
