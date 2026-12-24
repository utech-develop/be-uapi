package com.unou.application.dto.command;

import java.time.LocalDate;

public record SendQuotationCommand(Long requestId, String priceMode, Long adultPrice, Long childPrice,
        Long totalAmount, short depositPercent, LocalDate departDate, LocalDate validUntil,
        String adjustments, Long actorUserId, String description) {}
