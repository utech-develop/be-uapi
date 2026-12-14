package com.unou.presentation.rest.response.travel;

import java.time.Instant;

public record DestinationResponse(Long id, String slug, String name, String region, String province,
                                 String intro, String coverUrl, Integer sortOrder, String status,
                                 Instant createdAt, Instant updatedAt) {
}
