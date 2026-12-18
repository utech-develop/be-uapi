package com.unou.presentation.rest.controller.auth;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.AuthRequests.Login;
import com.unou.presentation.rest.request.auth.AuthRequests.Register;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Đăng ký tài khoản bằng số điện thoại và mật khẩu")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResult register(@Valid @RequestBody Register request) {
        return auth.register(request.phone(), request.password(), request.fullName());
    }

    @Operation(summary = "Đăng nhập bằng số điện thoại và mật khẩu")
    @PostMapping("/login")
    public AuthResult login(@Valid @RequestBody Login request) {
        return auth.login(request.phone(), request.password());
    }

    @Operation(summary = "Xem tài khoản đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }
}
