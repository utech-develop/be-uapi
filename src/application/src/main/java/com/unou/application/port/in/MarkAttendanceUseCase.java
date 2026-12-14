package com.unou.application.port.in;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.domain.model.travel.AttendanceRecord;
import java.util.List;
import com.unou.application.dto.result.AttendanceStatsResult;

public interface MarkAttendanceUseCase {
    AttendanceRecord execute(MarkAttendanceCommand command);
    List<AttendanceRecord> list(Long eventId, Long stopId);
    AttendanceStatsResult stats(Long eventId, Long stopId);
}
