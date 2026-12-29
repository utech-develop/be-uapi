package com.unou.application.exception;

/** Tài khoản mạng xã hội hoặc email của nó đã thuộc về user khác. Trả HTTP 409. */
public class SocialIdentityConflictException extends ApplicationException {
    public SocialIdentityConflictException(String message) { super(message); }
}
