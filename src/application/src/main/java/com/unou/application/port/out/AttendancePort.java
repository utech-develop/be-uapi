package com.unou.application.port.out;

import com.unou.application.dto.command.MarkAttendanceCommand;
import com.unou.domain.model.travel.AttendanceRecord;
import java.util.List;

public interface AttendancePort {
    AttendanceRecord mark(MarkAttendanceCommand command);
    List<AttendanceRecord> list(Long eventId, Long stopId);
}
