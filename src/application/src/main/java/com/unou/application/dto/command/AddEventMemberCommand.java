package com.unou.application.dto.command;

public record AddEventMemberCommand(Long eventId, Long userId, Long employeeId, Long roleId, Long actorUserId) {
}
