package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotNull;

public record AddEventMemberRequest(@NotNull Long userId, Long employeeId, Long roleId, Long actorUserId) {
}
