package com.unou.application.dto.command;

public record ChangeEventTaskStatusCommand(Long eventId, Long taskId, String status, Long actorUserId) {
}
