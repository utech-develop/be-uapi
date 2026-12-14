package com.unou.application.usecase.travel;

import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.ManageGuideArticlesUseCase;
import com.unou.application.port.out.GuideArticleManagementPort;
import com.unou.domain.model.travel.GuideArticle;
import lombok.RequiredArgsConstructor;
import java.util.Set;

@RequiredArgsConstructor
public class ManageGuideArticlesService implements ManageGuideArticlesUseCase {
    private final GuideArticleManagementPort articles;
    @Override public GuideArticle save(SaveGuideArticleCommand c) {
        if (c.categoryId() == null || blank(c.slug()) || blank(c.title()) || blank(c.content()) || c.actorUserId() == null)
            throw new ApplicationException("Category, slug, title, content and author are required");
        if (!Set.of("DRAFT", "PUBLISHED", "HIDDEN").contains(c.status())) throw new ApplicationException("Invalid article status");
        return articles.save(c);
    }
    private boolean blank(String s) { return s == null || s.isBlank(); }
}
