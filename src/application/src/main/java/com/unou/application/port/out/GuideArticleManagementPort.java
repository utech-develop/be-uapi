package com.unou.application.port.out;

import com.unou.application.dto.command.SaveGuideArticleCommand;
import com.unou.domain.model.travel.GuideArticle;

public interface GuideArticleManagementPort { GuideArticle save(SaveGuideArticleCommand command); }
