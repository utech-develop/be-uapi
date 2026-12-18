package com.unou.infrastructure.external.system;

import com.unou.application.exception.ApplicationException;
import com.unou.application.port.out.OtpDeliveryPort;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DevelopmentOtpDeliveryAdapter implements OtpDeliveryPort {
    private final Environment environment;

    @Override
    public String challengeCode(String generatedCode) {
        boolean development = Arrays.asList(environment.getActiveProfiles()).contains("dev");
        return development ? environment.getProperty("auth.otp.fixed-code", "123456") : generatedCode;
    }

    @Override
    public String send(String phone, String code) {
        boolean development = Arrays.asList(environment.getActiveProfiles()).contains("dev");
        if (development) return environment.getProperty("auth.otp.expose-code", Boolean.class, false) ? code : null;
        throw new ApplicationException("Chưa cấu hình cổng gửi SMS OTP");
    }
}
