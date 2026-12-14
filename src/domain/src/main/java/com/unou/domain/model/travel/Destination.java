package com.unou.domain.model.travel;

import java.time.Instant;

/** Public destination content. Persistence concerns stay in infrastructure. */
public record Destination(Long id, String slug, String name, String region, String province,
                          String intro, String coverUrl, Integer sortOrder, String status,
                          Instant createdAt, Instant updatedAt) {
}
