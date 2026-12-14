package com.unou.application.dto.result;

import java.time.LocalDate;
import java.time.Instant;

public record ParticipantResult(Long id, Long eventId, String fullName, String phone, String email,
                                String idNumber, LocalDate birthDate, String gender, String ticketCode,
                                String ticketStatus, Instant ticketSentAt) {
}
