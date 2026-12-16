package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.CreateEventStopCommand;
import com.unou.application.dto.command.RegisterParticipantCommand;
import com.unou.application.dto.command.CreateEventPhaseCommand;
import com.unou.application.dto.command.AddEventMemberCommand;
import com.unou.application.dto.command.MarkParticipantTicketSentCommand;
import com.unou.application.dto.result.EventStopResult;
import com.unou.application.dto.result.ParticipantResult;
import com.unou.application.dto.result.EventPhaseResult;
import com.unou.application.dto.result.EventMemberResult;
import com.unou.application.port.in.EventOperationsUseCase;
import com.unou.presentation.rest.request.travel.CreateEventStopRequest;
import com.unou.presentation.rest.request.travel.RegisterParticipantRequest;
import com.unou.presentation.rest.request.travel.CreateEventPhaseRequest;
import com.unou.presentation.rest.request.travel.AddEventMemberRequest;
import com.unou.presentation.rest.response.travel.EventStopResponse;
import com.unou.presentation.rest.response.travel.ParticipantResponse;
import com.unou.presentation.rest.response.travel.EventPhaseResponse;
import com.unou.presentation.rest.response.travel.EventMemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/events/{eventId}")
@RequiredArgsConstructor
public class EventOperationsController {
    private final EventOperationsUseCase operations;

    @Operation(summary = "Thêm điểm dừng")
    @PostMapping("/stops") public EventStopResponse addStop(@PathVariable Long eventId, @Valid @RequestBody CreateEventStopRequest r) {
        return toResponse(operations.addStop(new CreateEventStopCommand(eventId, r.sortOrder(), r.name(), r.address(), r.latitude(),
                r.longitude(), r.gatherAt(), r.startAt(), r.endAt(), r.requiresCheckin(), r.description(), r.actorUserId())));
    }
    @Operation(summary = "Xem điểm dừng sự kiện")
    @GetMapping("/stops") public List<EventStopResponse> stops(@PathVariable Long eventId) {
        return operations.listStops(eventId).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Thêm người tham gia")
    @PostMapping("/participants") public ParticipantResponse register(@PathVariable Long eventId, @Valid @RequestBody RegisterParticipantRequest r) {
        return toResponse(operations.register(new RegisterParticipantCommand(eventId, r.fullName(), r.phone(), r.email(), r.idNumber(),
                r.birthDate(), r.gender(), r.actorUserId())));
    }
    @Operation(summary = "Xem người tham gia")
    @GetMapping("/participants") public List<ParticipantResponse> participants(@PathVariable Long eventId) {
        return operations.listParticipants(eventId).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Đánh dấu vé đã gửi")
    @PostMapping("/participants/{participantId}/ticket-sent")
    public ParticipantResponse markTicketSent(@PathVariable Long eventId, @PathVariable Long participantId,
            @RequestParam(required = false) Long actorUserId) {
        return toResponse(operations.markTicketSent(new MarkParticipantTicketSentCommand(eventId, participantId, actorUserId)));
    }
    @Operation(summary = "Thêm giai đoạn chuẩn bị")
    @PostMapping("/phases") public EventPhaseResponse addPhase(@PathVariable Long eventId, @Valid @RequestBody CreateEventPhaseRequest r) {
        return toResponse(operations.addPhase(new CreateEventPhaseCommand(eventId, r.name(), r.sortOrder(), r.startDate(), r.endDate(), r.description(), r.actorUserId())));
    }
    @Operation(summary = "Xem giai đoạn chuẩn bị")
    @GetMapping("/phases") public List<EventPhaseResponse> phases(@PathVariable Long eventId) {
        return operations.listPhases(eventId).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Thêm thành viên sự kiện")
    @PostMapping("/members") public EventMemberResponse addMember(@PathVariable Long eventId, @Valid @RequestBody AddEventMemberRequest r) {
        return toResponse(operations.addMember(new AddEventMemberCommand(eventId, r.userId(), r.employeeId(), r.roleId(), r.actorUserId())));
    }
    @Operation(summary = "Xem thành viên sự kiện")
    @GetMapping("/members") public List<EventMemberResponse> members(@PathVariable Long eventId) {
        return operations.listMembers(eventId).stream().map(this::toResponse).toList();
    }
    private EventStopResponse toResponse(EventStopResult r) {
        return new EventStopResponse(r.id(), r.eventId(), r.sortOrder(), r.name(), r.address(), r.latitude(), r.longitude(),
                r.gatherAt(), r.startAt(), r.endAt(), r.requiresCheckin());
    }
    private ParticipantResponse toResponse(ParticipantResult r) {
        return new ParticipantResponse(r.id(), r.eventId(), r.fullName(), r.phone(), r.email(), r.idNumber(), r.birthDate(),
                r.gender(), r.ticketCode(), r.ticketStatus(), r.ticketSentAt());
    }
    private EventPhaseResponse toResponse(EventPhaseResult r) {
        return new EventPhaseResponse(r.id(), r.eventId(), r.name(), r.sortOrder(), r.startDate(), r.endDate());
    }
    private EventMemberResponse toResponse(EventMemberResult r) {
        return new EventMemberResponse(r.id(), r.eventId(), r.userId(), r.employeeId(), r.roleId());
    }
}

