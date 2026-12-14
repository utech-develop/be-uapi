package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetGuideArticleUseCase;
import com.unou.application.port.out.GuideArticlePort;
import com.unou.domain.model.travel.GuideArticle;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetGuideArticleService implements GetGuideArticleUseCase {
    private final GuideArticlePort articles;
    @Override public GuideArticle execute(String slug) {
        return articles.findPublishedBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Guide article not found"));
    }
}
