package com.unou.application.port.in;

import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.domain.model.travel.GuideArticle;

public interface ManageGuideArticlesUseCase { GuideArticle save(SaveGuideArticleCommand command); }
