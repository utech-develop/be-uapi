package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterParticipantRequest(@NotBlank @Size(max = 120) String fullName,
                                         @Size(max = 20) String phone, @Email @Size(max = 200) String email,
                                         @Size(max = 20) String idNumber, LocalDate birthDate,
                                         String gender, Long actorUserId) {
}
