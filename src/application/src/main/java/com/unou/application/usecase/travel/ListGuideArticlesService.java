package com.unou.application.usecase.travel;

import com.unou.application.port.in.ListGuideArticlesUseCase;
import com.unou.application.port.out.GuideArticlePort;
import com.unou.domain.model.travel.GuideArticle;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class ListGuideArticlesService implements ListGuideArticlesUseCase {
    private final GuideArticlePort articles;
    @Override public List<GuideArticle> execute(String categorySlug, String keyword) { return articles.listPublished(categorySlug, keyword); }
}
