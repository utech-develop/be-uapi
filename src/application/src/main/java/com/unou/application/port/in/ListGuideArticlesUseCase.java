package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.GuideArticleResult;
import java.util.List;

public interface ListGuideArticlesUseCase { List<GuideArticleResult> execute(String categorySlug, String keyword); }
