package com.unou.infrastructure.persistence.adapter.travel;

import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.GuideArticleManagementPort;
import com.unou.domain.model.travel.GuideArticle;
import com.unou.infrastructure.persistence.entity.travel.PostJpaEntity;
import com.unou.infrastructure.persistence.entity.travel.enums.PublishStatus;
import com.unou.infrastructure.persistence.repository.travel.DestinationJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.PostCategoryJpaRepository;
import com.unou.infrastructure.persistence.repository.travel.PostJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class GuideArticleManagementPersistenceAdapter implements GuideArticleManagementPort {
    private final PostJpaRepository posts;
    private final PostCategoryJpaRepository categories;
    private final DestinationJpaRepository destinations;
    @Override @Transactional
    public GuideArticle save(SaveGuideArticleCommand c) {
        PostJpaEntity p = c.id() == null ? new PostJpaEntity() : posts.findById(c.id())
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));
        p.setCategory(categories.findById(c.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Guide category not found")));
        p.setDestination(c.destinationId() == null ? null : destinations.findById(c.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found")));
        p.setSlug(c.slug().trim().toLowerCase()); p.setTitle(c.title().trim()); p.setSummary(c.summary());
        p.setContent(c.content()); p.setCoverUrl(c.coverUrl()); p.setReadingMinutes(c.readingMinutes());
        PublishStatus status = PublishStatus.valueOf(c.status()); p.setStatus(status);
        p.setPublishedAt(status == PublishStatus.PUBLISHED ? (p.getPublishedAt() == null ? Instant.now() : p.getPublishedAt()) : null);
        if (c.id() == null) p.setCreatedBy(c.actorUserId());
        p.setUpdatedBy(c.actorUserId());
        p = posts.save(p);
        return new GuideArticle(p.getId(), p.getSlug(), p.getTitle(), p.getSummary(), p.getContent(), p.getCoverUrl(),
                p.getReadingMinutes(), p.getCategory().getSlug(), p.getCategory().getName(),
                p.getDestination() == null ? null : p.getDestination().getSlug(), p.getDestination() == null ? null : p.getDestination().getName(), p.getPublishedAt());
    }
}
