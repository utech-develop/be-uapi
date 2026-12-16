package com.unou.domain.service;

import java.time.Duration;
import java.time.LocalTime;

public final class Workday {
    private Workday() {}

    public record Credit(String mark, double units) {}

    public static Credit calculate(LocalTime start, LocalTime end, int pause, int grace,
                                   LocalTime in, LocalTime out) {
        long required = Duration.between(start, end).toMinutes() - pause;
        if (required <= 0 || pause < 0 || grace < 0 || grace >= required || out.isBefore(in)) {
            throw new IllegalArgumentException("Invalid shift");
        }
        long elapsed = Duration.between(in, out).toMinutes();
        if (elapsed * 2 < required) return new Credit("V", 0);
        if (elapsed + grace < required + pause) return new Credit("H", 0.5);
        return new Credit(in.isAfter(start.plusMinutes(grace)) ? "M" : "X", 1);
    }
}
