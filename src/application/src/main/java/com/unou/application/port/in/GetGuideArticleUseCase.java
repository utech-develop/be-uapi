package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.GuideArticleResult;

public interface GetGuideArticleUseCase { GuideArticleResult execute(String slug); }
