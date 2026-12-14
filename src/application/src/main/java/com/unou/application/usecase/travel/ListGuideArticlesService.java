package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListGuideArticlesUseCase;
import com.unou.application.port.out.GuideArticlePort;
import com.unou.domain.model.travel.GuideArticle;
import com.unou.application.dto.result.TravelResults.GuideArticleResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListGuideArticlesService implements ListGuideArticlesUseCase {
    private final GuideArticlePort articles;
    @Override public List<GuideArticleResult> execute(String categorySlug, String keyword) { return articles.listPublished(categorySlug, keyword).stream().map(TravelResultMapper::toResult).toList(); }
}
