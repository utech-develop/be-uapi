package com.unou.application.exception;

public class AccountAlreadyExistsException extends ApplicationException {
    public AccountAlreadyExistsException() { super("Số điện thoại đã được đăng ký"); }
}
