package com.unou.application.dto.command;

public record ChangeBookingStatusCommand(String code, String targetStatus,
                                         Long actorUserId, String reason) {
}
