package com.unou.application.usecase.travel;

import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.in.GetGuideArticleUseCase;
import com.unou.application.port.out.GuideArticlePort;
import com.unou.domain.model.travel.GuideArticle;
import com.unou.application.dto.result.TravelResults.GuideArticleResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetGuideArticleService implements GetGuideArticleUseCase {
    private final GuideArticlePort articles;
    @Override public GuideArticleResult execute(String slug) {
        return articles.findPublishedBySlug(slug).map(TravelResultMapper::toResult)
                .orElseThrow(() -> new ResourceNotFoundException("Guide article not found"));
    }
}
