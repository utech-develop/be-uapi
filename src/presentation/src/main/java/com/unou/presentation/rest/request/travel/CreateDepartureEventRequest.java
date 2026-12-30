package com.unou.presentation.rest.request.travel;

import jakarta.validation.constraints.NotNull;

public record CreateDepartureEventRequest(@NotNull Long actorUserId) {}
