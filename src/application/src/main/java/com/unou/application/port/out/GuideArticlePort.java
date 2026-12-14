package com.unou.application.port.out;

import com.unou.domain.model.travel.GuideArticle;
import java.util.List;
import java.util.Optional;

public interface GuideArticlePort {
    List<GuideArticle> listPublished(String categorySlug, String keyword);
    Optional<GuideArticle> findPublishedBySlug(String slug);
}
