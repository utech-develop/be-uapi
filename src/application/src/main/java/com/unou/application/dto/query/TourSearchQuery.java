package com.unou.application.dto.query;

public record TourSearchQuery(String keyword, Long destinationId, Long categoryId, Short minDays, Short maxDays,
                              Long minPrice, Long maxPrice, Integer month, int page, int size, String sort) {
}
