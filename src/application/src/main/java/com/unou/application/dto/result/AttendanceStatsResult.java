package com.unou.application.dto.result;

import java.math.BigDecimal;

public record AttendanceStatsResult(Long eventId, Long stopId, long total, long present, long late,
                                    long absent, long excused, long notChecked, BigDecimal attendanceRate) {
}
