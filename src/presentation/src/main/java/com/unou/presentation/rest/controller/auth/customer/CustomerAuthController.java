package com.unou.presentation.rest.controller.auth.customer;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.customer.CustomerOtpRequest;
import com.unou.presentation.rest.request.auth.customer.CustomerOtpVerifyRequest;
import com.unou.presentation.rest.request.auth.session.RefreshTokenRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/auth/customer")
@RequiredArgsConstructor
public class CustomerAuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Gửi mã OTP đăng ký hoặc đăng nhập khách hàng")
    @PostMapping("/otp")
    public com.unou.application.dto.result.OtpRequestResult requestOtp(@Valid @RequestBody CustomerOtpRequest request, HttpServletRequest http) {
        return auth.requestCustomerOtp(request.phone(), request.purpose(), http.getRemoteAddr());
    }

    @Operation(summary = "Xác minh OTP và đăng nhập hoặc tạo tài khoản khách hàng")
    @PostMapping("/verify")
    public AuthResult verifyOtp(@Valid @RequestBody CustomerOtpVerifyRequest request, HttpServletRequest http) {
        return auth.verifyCustomerOtp(request.phone(), request.code(), request.purpose(), request.fullName(),
                request.platform().name(), request.deviceName(), http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Xem tài khoản khách hàng đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }

    @Operation(summary = "Gia hạn phiên đăng nhập khách hàng")
    @PostMapping("/session/refresh")
    public AuthResult refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return auth.refresh(request.refreshToken(), "CUSTOMER");
    }

    @Operation(summary = "Đăng xuất tài khoản khách hàng")
    @PostMapping("/session/logout")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        auth.logout(request.refreshToken(), "CUSTOMER");
    }
}
