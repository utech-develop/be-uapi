package com.unou.application.dto.result;

import java.time.LocalDate;
import java.time.Instant;

public record QuoteRequestResult(Long id, String code, Long tourId, Long companyId, String contactName,
        String contactPhone, String contactEmail, String groupName, boolean needVat, short adults,
        short children, LocalDate desiredDate, short flexDays, String pickup, Long budgetPerPax,
        String note, String status, Instant createdAt) {}
