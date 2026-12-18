package com.unou.application.port.in;

import com.unou.application.dto.result.AuthResult;

public interface AuthUseCase {
    AuthResult registerCustomer(String phone, String password, String fullName);
    AuthResult loginCustomer(String phone, String password);
    AuthResult loginAdmin(String phone, String password);
    AuthResult.Account me(long userId);
}
