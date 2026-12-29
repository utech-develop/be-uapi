package com.unou.application.port.in;

import com.unou.application.dto.result.AuthResult;
import com.unou.application.dto.result.OtpRequestResult;
import com.unou.application.dto.command.AuthOtpPurpose;
import com.unou.application.dto.command.SocialProvider;
import com.unou.application.dto.result.LinkedIdentityResult;
import java.util.List;

public interface AuthUseCase {
    AuthResult.Account me(long userId);
    /** Đúng một trong phone (SMS) hoặc email; kênh phải được bật ở auth.otp.channels.customer. */
    OtpRequestResult requestCustomerOtp(String phone, String email, AuthOtpPurpose purpose, String ip);
    AuthResult verifyCustomerOtp(String phone, String email, String code, AuthOtpPurpose purpose, String fullName,
                                 String platform, String deviceName, String ip, String userAgent);
    /** Đúng một trong phone (SMS) hoặc email; kênh phải được bật ở auth.otp.channels.admin. */
    OtpRequestResult requestAdminOtp(String phone, String email, String ip);
    AuthResult verifyAdminOtp(String phone, String email, String code, String platform, String deviceName,
                              String ip, String userAgent);
    AuthResult refresh(String refreshToken, String expectedAccountType);
    void logout(String refreshToken, String expectedAccountType);

    /** Đăng nhập khách bằng Google/Facebook; chưa có tài khoản thì tạo CUSTOMER. */
    AuthResult loginCustomerWithSocial(SocialProvider provider, String token, String platform, String deviceName,
                                       String ip, String userAgent);
    /** Đăng nhập cổng admin; chỉ identity đã liên kết, không tạo tài khoản. */
    AuthResult loginAdminWithSocial(SocialProvider provider, String token, String platform, String deviceName,
                                    String ip, String userAgent);
    List<LinkedIdentityResult> socialIdentities(long userId);
    List<LinkedIdentityResult> linkSocialIdentity(long userId, SocialProvider provider, String token);
    void unlinkSocialIdentity(long userId, SocialProvider provider);
}
