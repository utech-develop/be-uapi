package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.port.out.GuideArticlePort;
import com.unou.domain.model.travel.GuideArticle;
import com.unou.infrastructure.persistence.entity.travel.PostJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;
import com.unou.infrastructure.persistence.repository.travel.PostJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GuideArticlePersistenceAdapter implements GuideArticlePort {
    private final PostJpaRepository posts;
    @Override @Transactional(readOnly = true)
    public List<GuideArticle> listPublished(String categorySlug, String keyword) {
        return posts.listPublished(PublishStatus.PUBLISHED, emptyToNull(categorySlug), emptyToNull(keyword)).stream().map(this::toDomain).toList();
    }
    @Override @Transactional(readOnly = true)
    public Optional<GuideArticle> findPublishedBySlug(String slug) {
        return posts.findBySlugAndStatus(slug, PublishStatus.PUBLISHED).map(this::toDomain);
    }
    private String emptyToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private GuideArticle toDomain(PostJpaEntity p) {
        return new GuideArticle(p.getId(), p.getSlug(), p.getTitle(), p.getSummary(), p.getContent(), p.getCoverUrl(),
                p.getReadingMinutes(), p.getCategory().getSlug(), p.getCategory().getName(),
                p.getDestination() == null ? null : p.getDestination().getSlug(),
                p.getDestination() == null ? null : p.getDestination().getName(), p.getPublishedAt());
    }
}
