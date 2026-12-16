package com.unou.application.exception;

public class ScheduleConflictException extends ApplicationException {
    public ScheduleConflictException() {
        super("Nhân viên đã có lịch trong khoảng thời gian này");
    }

    public ScheduleConflictException(String message) {
        super(message);
    }
}
