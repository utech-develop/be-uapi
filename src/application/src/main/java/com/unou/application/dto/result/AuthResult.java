package com.unou.application.dto.result;

public record AuthResult(String accessToken, String tokenType, long expiresIn, Account account) {
    public record Account(long id, String phone, String fullName, String accountType) {}
}
