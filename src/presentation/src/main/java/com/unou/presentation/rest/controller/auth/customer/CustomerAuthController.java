package com.unou.presentation.rest.controller.auth.customer;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.social.SocialLinkRequest;
import com.unou.presentation.rest.request.auth.social.SocialLoginRequest;
import java.util.List;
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

    @Operation(summary = "Gửi mã OTP đăng ký hoặc đăng nhập khách hàng qua SMS (phone) hoặc email")
    @PostMapping("/otp")
    public com.unou.application.dto.result.OtpRequestResult requestOtp(@Valid @RequestBody CustomerOtpRequest request, HttpServletRequest http) {
        return auth.requestCustomerOtp(request.phone(), request.email(), request.purpose(), http.getRemoteAddr());
    }

    @Operation(summary = "Xác minh OTP và đăng nhập hoặc tạo tài khoản khách hàng")
    @PostMapping("/verify")
    public AuthResult verifyOtp(@Valid @RequestBody CustomerOtpVerifyRequest request, HttpServletRequest http) {
        return auth.verifyCustomerOtp(request.phone(), request.email(), request.code(), request.purpose(), request.fullName(),
                request.platform().name(), request.deviceName(), http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Đăng nhập khách hàng bằng Google hoặc Facebook; chưa có tài khoản thì tự tạo")
    @PostMapping("/social")
    public AuthResult socialLogin(@Valid @RequestBody SocialLoginRequest request, HttpServletRequest http) {
        return auth.loginCustomerWithSocial(request.provider(), request.token(), request.platform().name(),
                request.deviceName(), http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Xem các tài khoản Google/Facebook đã liên kết")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/identities")
    public List<LinkedIdentityResult> identities(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.socialIdentities(userId);
    }

    @Operation(summary = "Liên kết tài khoản Google/Facebook vào tài khoản khách hàng đang đăng nhập")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/identities")
    public List<LinkedIdentityResult> linkIdentity(@RequestAttribute("authenticatedUserId") long userId,
                                                   @Valid @RequestBody SocialLinkRequest request) {
        return auth.linkSocialIdentity(userId, request.provider(), request.token());
    }

    @Operation(summary = "Huỷ liên kết tài khoản Google/Facebook")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/identities/{provider}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkIdentity(@RequestAttribute("authenticatedUserId") long userId, @PathVariable SocialProvider provider) {
        auth.unlinkSocialIdentity(userId, provider);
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
