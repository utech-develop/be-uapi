package com.unou.application.port.out;

public interface AccessTokenPort {
    String issue(long userId, long ttlSeconds);
    long subject(String token);
}
