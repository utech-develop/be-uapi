package com.unou.application.usecase.travel;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.MarkAttendanceUseCase;
import com.unou.application.port.out.AttendancePort;
import com.unou.domain.model.travel.AttendanceRecord;
import com.unou.application.dto.result.TravelResults.AttendanceResult;
import com.unou.application.mapper.TravelResultMapper;
import lombok.RequiredArgsConstructor;
import java.util.Set;
import java.util.List;
import com.unou.application.dto.result.AttendanceStatsResult;
import java.math.BigDecimal;
import java.math.RoundingMode;

@RequiredArgsConstructor
public class MarkAttendanceService implements MarkAttendanceUseCase {
    private final AttendancePort attendance;
    @Override public List<AttendanceResult> list(Long eventId, Long stopId) { return attendance.list(eventId, stopId).stream().map(TravelResultMapper::toResult).toList(); }
    @Override public AttendanceStatsResult stats(Long eventId, Long stopId) {
        List<AttendanceRecord> rows = attendance.list(eventId, stopId);
        long present = rows.stream().filter(r -> "PRESENT".equals(r.status())).count();
        long late = rows.stream().filter(r -> "LATE".equals(r.status())).count();
        long absent = rows.stream().filter(r -> "ABSENT".equals(r.status())).count();
        long excused = rows.stream().filter(r -> "EXCUSED".equals(r.status())).count();
        long unchecked = rows.stream().filter(r -> "NOT_CHECKED".equals(r.status())).count();
        long attended = present + late;
        BigDecimal rate = rows.isEmpty() ? BigDecimal.ZERO : BigDecimal.valueOf(attended).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(rows.size()), 2, RoundingMode.HALF_UP);
        return new AttendanceStatsResult(eventId, stopId, rows.size(), present, late, absent, excused, unchecked, rate);
    }
    @Override public AttendanceResult execute(MarkAttendanceCommand command) {
        if (!Set.of("PRESENT", "LATE", "ABSENT", "EXCUSED").contains(command.status())) throw new ApplicationException("Invalid attendance status");
        if (!Set.of("QR", "MANUAL").contains(command.method())) throw new ApplicationException("Invalid attendance method");
        if (command.eventId() == null || command.stopId() == null || command.checkedBy() == null) throw new ApplicationException("Event, stop and checker are required");
        if ("QR".equals(command.method()) && (command.ticketCode() == null || command.ticketCode().isBlank())) throw new ApplicationException("Ticket code is required for QR check-in");
        if ("MANUAL".equals(command.method()) && command.participantId() == null) throw new ApplicationException("Participant is required for manual check-in");
        return TravelResultMapper.toResult(attendance.mark(command));
    }
}
