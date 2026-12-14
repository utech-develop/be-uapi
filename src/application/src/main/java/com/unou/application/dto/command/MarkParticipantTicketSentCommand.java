package com.unou.application.dto.command;

public record MarkParticipantTicketSentCommand(Long eventId, Long participantId, Long actorUserId) {
}
