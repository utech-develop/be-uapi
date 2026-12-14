package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveGuideArticleRequest(@NotNull Long categoryId, Long destinationId,
                                     @NotBlank @Size(max = 160) String slug,
                                     @NotBlank @Size(max = 250) String title,
                                     @Size(max = 500) String summary, @NotBlank String content,
                                     @Size(max = 500) String coverUrl, Short readingMinutes,
                                     @NotBlank String status, @NotNull Long actorUserId) {
}
