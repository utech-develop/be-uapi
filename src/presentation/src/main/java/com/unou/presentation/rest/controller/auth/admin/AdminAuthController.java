package com.unou.presentation.rest.controller.auth.admin;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.social.SocialLinkRequest;
import com.unou.presentation.rest.request.auth.social.SocialLoginRequest;
import java.util.List;
import com.unou.presentation.rest.request.auth.admin.AdminOtpRequest;
import com.unou.presentation.rest.request.auth.admin.AdminOtpVerifyRequest;
import com.unou.presentation.rest.request.auth.session.RefreshTokenRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {
    private final AuthUseCase auth;

    @Operation(summary = "Gửi OTP đăng nhập SUPER_ADMIN, BUSINESS_OWNER hoặc INDIVIDUAL qua SMS (phone) hoặc email")
    @PostMapping("/otp")
    public com.unou.application.dto.result.OtpRequestResult requestOtp(@Valid @RequestBody AdminOtpRequest request, HttpServletRequest http) {
        return auth.requestAdminOtp(request.phone(), request.email(), http.getRemoteAddr());
    }

    @Operation(summary = "Xác minh OTP và đăng nhập cổng admin")
    @PostMapping("/verify")
    public AuthResult verifyOtp(@Valid @RequestBody AdminOtpVerifyRequest request, HttpServletRequest http) {
        return auth.verifyAdminOtp(request.phone(), request.email(), request.code(), request.platform().name(), request.deviceName(),
                http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Đăng nhập cổng admin bằng Google hoặc Facebook đã liên kết")
    @PostMapping("/social")
    public AuthResult socialLogin(@Valid @RequestBody SocialLoginRequest request, HttpServletRequest http) {
        return auth.loginAdminWithSocial(request.provider(), request.token(), request.platform().name(),
                request.deviceName(), http.getRemoteAddr(), http.getHeader("User-Agent"));
    }

    @Operation(summary = "Xem các tài khoản Google/Facebook đã liên kết")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/identities")
    public List<LinkedIdentityResult> identities(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.socialIdentities(userId);
    }

    @Operation(summary = "Liên kết tài khoản Google/Facebook vào tài khoản quản trị đang đăng nhập")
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

    @Operation(summary = "Xem tài khoản đang đăng nhập cổng admin")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public AuthResult.Account me(@RequestAttribute("authenticatedUserId") long userId) {
        return auth.me(userId);
    }

    @Operation(summary = "Gia hạn phiên đăng nhập quản trị")
    @PostMapping("/session/refresh")
    public AuthResult refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return auth.refresh(request.refreshToken(), "ADMIN_PORTAL");
    }

    @Operation(summary = "Đăng xuất tài khoản quản trị")
    @PostMapping("/session/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        auth.logout(request.refreshToken(), "ADMIN_PORTAL");
    }
}
