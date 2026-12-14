package com.unou.application.port.in;

import com.unou.domain.model.travel.GuideArticle;

public interface GetGuideArticleUseCase { GuideArticle execute(String slug); }
