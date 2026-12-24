package com.unou.application.dto.command;

public record SaveTourCommand(Long id, Long companyId, Long categoryId, String slug, String title,
                              short durationDays, short durationNights, String departFrom, String transport,
                              String cancelPolicy, String description, Long actorUserId, String code, String summary,
                              String meetingPoint, String saleMode, Short privateMinPax, Long privateRefPrice) {
}
