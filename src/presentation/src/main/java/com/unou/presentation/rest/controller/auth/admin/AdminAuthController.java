package com.unou.presentation.rest.controller.auth.admin;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.admin.AdminLoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Đăng nhập tài khoản quản trị")
    @PostMapping("/login")
    public AuthResult login(@Valid @RequestBody AdminLoginRequest request) {
        return auth.loginAdmin(request.phone(), request.password());
    }

    @Operation(summary = "Xem tài khoản quản trị đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }
}
