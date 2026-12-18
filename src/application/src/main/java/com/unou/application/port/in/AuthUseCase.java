package com.unou.application.port.in;

import com.unou.application.dto.result.AuthResult;

public interface AuthUseCase {
    AuthResult register(String phone, String password, String fullName);
    AuthResult login(String phone, String password);
    AuthResult.Account me(long userId);
}
