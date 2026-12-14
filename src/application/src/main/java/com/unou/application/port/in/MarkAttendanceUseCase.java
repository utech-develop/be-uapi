package com.unou.application.port.in;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.application.dto.result.TravelResults.AttendanceResult;
import java.util.List;
import com.unou.application.dto.result.AttendanceStatsResult;

public interface MarkAttendanceUseCase {
    AttendanceResult execute(MarkAttendanceCommand command);
    List<AttendanceResult> list(Long eventId, Long stopId);
    AttendanceStatsResult stats(Long eventId, Long stopId);
}
