package com.unou.application.dto.command;

public record CreateBookingCommand(Long departureId, Long userId, String contactName, String contactPhone,
                                   String contactEmail, short adults, short children, String description) {
}
