package com.unou.application.port.out;

import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.result.SignupCompletionResult;
import java.time.Instant;

public interface BusinessSignupPort {
    long createPending(BusinessSignupCommand command, String normalizedPhone, String otpHash, Instant now, Instant otpExpiresAt);
    SignupCompletionResult confirm(long signupId, String code, Instant now);
}
