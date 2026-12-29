package com.unou.application.exception;

/** Đăng nhập mạng xã hội thất bại: token không hợp lệ hoặc tài khoản chưa liên kết. Trả HTTP 401. */
public class SocialAuthenticationException extends ApplicationException {
    public SocialAuthenticationException(String message) { super(message); }
}
