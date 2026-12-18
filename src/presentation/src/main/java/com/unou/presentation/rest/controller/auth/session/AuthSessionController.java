package com.unou.presentation.rest.controller.auth.session;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.port.in.AuthUseCase;
import com.unou.presentation.rest.request.auth.session.RefreshTokenRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthSessionController {
    private final AuthUseCase auth;

    @Operation(summary = "Làm mới access token bằng refresh token")
    @PostMapping("/refresh")
    public AuthResult refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return auth.refresh(request.refreshToken());
    }

    @Operation(summary = "Đăng xuất và thu hồi phiên")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        auth.logout(request.refreshToken());
    }
}
