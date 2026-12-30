package com.unou.application.dto.result;

public record AuthResult(String accessToken, String refreshToken, String tokenType, long expiresIn, Account account) {
    public record Account(long id, String phone, String email, String fullName, String accountType, Long companyId) {}
}
