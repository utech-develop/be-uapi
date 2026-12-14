package com.unou.application.port.in;

import com.unou.domain.model.travel.GuideArticle;
import java.util.List;

public interface ListGuideArticlesUseCase { List<GuideArticle> execute(String categorySlug, String keyword); }
