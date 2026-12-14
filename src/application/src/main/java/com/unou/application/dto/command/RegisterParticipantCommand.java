package com.unou.application.dto.command;

import java.time.LocalDate;

public record RegisterParticipantCommand(Long eventId, String fullName, String phone, String email,
                                         String idNumber, LocalDate birthDate, String gender, Long actorUserId) {
}
