package com.unou.application.dto.command;

import java.time.LocalDate;

public record SaveQuoteRequestCommand(Long tourId, Long userId, String contactName, String contactPhone,
        String contactEmail, String groupName, boolean needVat, short adults, short children,
        LocalDate desiredDate, short flexDays, String pickup, Long budgetPerPax, String note) {}
