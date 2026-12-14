package com.unou.presentation.rest.response.travel;

import java.time.LocalDate;
import java.time.Instant;

public record ParticipantResponse(Long id, Long eventId, String fullName, String phone, String email,
                                  String idNumber, LocalDate birthDate, String gender, String ticketCode,
                                  String ticketStatus, Instant ticketSentAt) {
}
