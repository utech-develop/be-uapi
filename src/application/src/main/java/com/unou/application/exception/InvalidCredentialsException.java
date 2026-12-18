package com.unou.application.exception;

public class InvalidCredentialsException extends ApplicationException {
    public InvalidCredentialsException() { super("Thông tin xác thực không hợp lệ hoặc mã OTP đã hết hạn"); }
}
