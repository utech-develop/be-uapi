package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record GuideArticleResponse(Long id, String slug, String title, String summary, String content, String coverUrl,
                                   Short readingMinutes, String categorySlug, String categoryName,
                                   String destinationSlug, String destinationName, Instant publishedAt) {
}
