package com.unou.presentation.rest.controller.auth.admin;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.admin.AdminOtpRequest;
import com.unou.presentation.rest.request.auth.admin.AdminOtpVerifyRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Gửi mã OTP đăng nhập quản trị")
    @PostMapping("/otp")
    public com.unou.application.dto.result.OtpRequestResult requestOtp(@Valid @RequestBody AdminOtpRequest request, HttpServletRequest http) {
        return auth.requestAdminOtp(request.phone(), http.getRemoteAddr());
    }

    @Operation(summary = "Xác minh OTP và đăng nhập quản trị")
    @PostMapping("/verify")
    public AuthResult verifyOtp(@Valid @RequestBody AdminOtpVerifyRequest request, HttpServletRequest http) {
        return auth.verifyAdminOtp(request.phone(), request.code(), request.platform().name(), request.deviceName(),
                http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Xem tài khoản quản trị đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }
}
