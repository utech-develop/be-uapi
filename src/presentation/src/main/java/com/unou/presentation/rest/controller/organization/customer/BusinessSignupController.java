package com.unou.presentation.rest.controller.organization.customer;

import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.result.SignupCompletionResult;
import com.unou.application.dto.result.SignupResult;
import com.unou.application.port.in.BusinessSignupUseCase;
import com.unou.presentation.rest.request.organization.BusinessSignupConfirmRequest;
import com.unou.presentation.rest.request.organization.BusinessSignupRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/signups")
public class BusinessSignupController {
    private final BusinessSignupUseCase signup;

    @PostMapping
    public SignupResult register(@Valid @RequestBody BusinessSignupRequest request, HttpServletRequest http) {
        return signup.register(new BusinessSignupCommand(request.accountType(), request.fullName(), request.phone(),
                request.email(), request.companyName(), request.companyType(), request.inviteCode(), request.termsAccepted(),
                http.getRemoteAddr(), http.getHeader("User-Agent")));
    }

    @PostMapping("/{signupId}/confirm")
    public SignupCompletionResult confirm(@PathVariable long signupId, @Valid @RequestBody BusinessSignupConfirmRequest request) {
        return signup.confirm(signupId, request.code());
    }
}
