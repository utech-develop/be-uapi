package com.unou.application.dto.command;

public record ChangeDepartureStatusCommand(Long tourId, Long departureId, String status, Long actorUserId) {
}
