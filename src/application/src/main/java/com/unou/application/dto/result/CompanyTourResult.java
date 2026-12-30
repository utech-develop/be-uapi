package com.unou.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record CompanyTourResult(Long id, String slug, String title, short durationDays, short durationNights,
        String departFrom, Long priceFrom, LocalDate nextDeparture, String categoryName, Long companyId, String status,
        String code, String pickup, String description, String saleMode, Short minGroupSize, Long referencePrice,
        String summary, String transport, Instant updatedAt, List<String> destinationNames, int imageCount, String coverImage) {}
