package com.unou.presentation.rest.controller.travel.admin;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.application.port.in.MarkAttendanceUseCase;
import com.unou.application.dto.result.TravelResults.AttendanceResult;
import com.unou.presentation.rest.request.travel.MarkAttendanceRequest;
import com.unou.presentation.rest.response.travel.AttendanceResponse;
import com.unou.presentation.rest.response.travel.AttendanceStatsResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/v1/events/{eventId}/stops/{stopId}/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final MarkAttendanceUseCase markAttendance;
    @Operation(summary = "Xem danh sách điểm danh")
    @GetMapping public List<AttendanceResponse> list(@PathVariable Long eventId, @PathVariable Long stopId) {
        return markAttendance.list(eventId, stopId).stream().map(this::toResponse).toList();
    }
    @Operation(summary = "Xem thống kê điểm danh")
    @GetMapping("/stats") public AttendanceStatsResponse stats(@PathVariable Long eventId, @PathVariable Long stopId) {
        var s = markAttendance.stats(eventId, stopId);
        return new AttendanceStatsResponse(s.eventId(), s.stopId(), s.total(), s.present(), s.late(), s.absent(), s.excused(), s.notChecked(), s.attendanceRate());
    }
    @Operation(summary = "Ghi nhận điểm danh")
    @PostMapping public AttendanceResponse mark(@PathVariable Long eventId, @PathVariable Long stopId,
                                                @Valid @RequestBody MarkAttendanceRequest request) {
        return toResponse(markAttendance.execute(new MarkAttendanceCommand(eventId, stopId, request.participantId(),
                request.ticketCode(), request.status(), request.method(), request.checkedBy())));
    }
    private AttendanceResponse toResponse(AttendanceResult a) {
        return new AttendanceResponse(a.id(), a.eventId(), a.stopId(), a.participantId(), a.participantName(),
                a.phone(), a.status(), a.method(), a.checkedAt(), a.checkedBy());
    }
}

