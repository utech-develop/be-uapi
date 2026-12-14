package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MarkAttendanceRequest(Long participantId, String ticketCode, @NotBlank String status,
                                    @NotBlank String method, @NotNull Long checkedBy) {
}
