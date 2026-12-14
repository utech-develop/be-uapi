package com.unou.application.port.in;

import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.application.dto.result.TravelResults.GuideArticleResult;

public interface ManageGuideArticlesUseCase { GuideArticleResult save(SaveGuideArticleCommand command); }
