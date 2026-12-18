package com.unou.presentation.rest.controller.auth.customer;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.customer.CustomerLoginRequest;
import com.unou.presentation.rest.request.auth.customer.CustomerRegistrationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/customer")
@RequiredArgsConstructor
public class CustomerAuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Đăng ký tài khoản khách hàng")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResult register(@Valid @RequestBody CustomerRegistrationRequest request) {
        return auth.registerCustomer(request.phone(), request.password(), request.fullName());
    }

    @Operation(summary = "Đăng nhập tài khoản khách hàng")
    @PostMapping("/login")
    public AuthResult login(@Valid @RequestBody CustomerLoginRequest request) {
        return auth.loginCustomer(request.phone(), request.password());
    }

    @Operation(summary = "Xem tài khoản khách hàng đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }
}
