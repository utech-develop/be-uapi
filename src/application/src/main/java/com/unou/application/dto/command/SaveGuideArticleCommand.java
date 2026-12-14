package com.unou.application.dto.command;

public record SaveGuideArticleCommand(Long id, Long categoryId, Long destinationId, String slug, String title,
                                      String summary, String content, String coverUrl, Short readingMinutes,
                                      String status, Long actorUserId) {
}
