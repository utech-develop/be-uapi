package com.unou.application.dto.result;

import java.time.LocalDate;
import java.time.Instant;

public record QuotationResult(Long id, Long requestId, short versionNo, String priceMode, Long adultPrice,
        Long childPrice, Long totalAmount, short depositPercent, LocalDate departDate, LocalDate validUntil,
        String adjustments, String status, Instant sentAt, Long sentBy) {}
