package com.unou.application.port.in;

import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.result.SignupCompletionResult;
import com.unou.application.dto.result.SignupResult;

public interface BusinessSignupUseCase {
    SignupResult register(BusinessSignupCommand command);
    SignupCompletionResult confirm(long signupId, String code);
}
