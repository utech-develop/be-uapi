package com.unou.application.dto.command;

public record ReviewTourCommand(Long tourId, Long reviewerId, boolean approved, String reviewNote) {
}
