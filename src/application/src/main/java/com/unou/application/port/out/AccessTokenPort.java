package com.unou.application.port.out;

public interface AccessTokenPort {
    String issue(long userId, String accountType, long ttlSeconds);
    TokenIdentity identity(String token);
    String newRefreshToken();

    record TokenIdentity(long userId, String accountType) {}
}
