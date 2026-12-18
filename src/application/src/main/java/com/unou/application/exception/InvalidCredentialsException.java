package com.unou.application.exception;

public class InvalidCredentialsException extends ApplicationException {
    public InvalidCredentialsException() { super("Số điện thoại hoặc mật khẩu không đúng"); }
}
