package com.unou.presentation.rest.response.travel;

import java.math.BigDecimal;

public record AttendanceStatsResponse(Long eventId, Long stopId, long total, long present, long late,
                                      long absent, long excused, long notChecked, BigDecimal attendanceRate) {
}
