package com.unou.application.port.in;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.dto.result.OtpRequestResult;
import com.unou.application.dto.command.AuthOtpPurpose;

public interface AuthUseCase {
    AuthResult.Account me(long userId);
    OtpRequestResult requestCustomerOtp(String phone, AuthOtpPurpose purpose, String ip);
    AuthResult verifyCustomerOtp(String phone, String code, AuthOtpPurpose purpose, String fullName,
                                 String platform, String deviceName, String ip, String userAgent);
    OtpRequestResult requestAdminOtp(String phone, String ip);
    AuthResult verifyAdminOtp(String phone, String code, String platform, String deviceName, String ip, String userAgent);
    AuthResult refresh(String refreshToken, String expectedAccountType);
    void logout(String refreshToken, String expectedAccountType);
}
