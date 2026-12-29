package com.unou.application.usecase;

import com.unou.application.dto.command.BusinessSignupCommand;
import com.unou.application.dto.result.SignupResult;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.BusinessSignupUseCase;
import com.unou.application.port.out.AuthPort;
import com.unou.application.port.out.BusinessSignupPort;
import com.unou.application.dto.command.EmailTemplateCode;
import com.unou.application.dto.command.OtpChannel;
import com.unou.application.dto.command.OtpFlow;
import com.unou.application.dto.command.OtpTarget;
import java.util.List;
import java.util.Map;
import java.time.Instant;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class BusinessSignupService implements BusinessSignupUseCase {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{9,15}$");
    private static final Set<String> COMPANY_TYPES = Set.of("TRAVEL_DOMESTIC", "TRAVEL_INTL", "AGENCY", "EVENT", "OTHER");
    private final BusinessSignupPort signups;
    private final AuthPort auth;
    private final OtpDispatcher otp;

    public BusinessSignupService(BusinessSignupPort signups, AuthPort auth, OtpDispatcher otp) {
        this.signups = signups; this.auth = auth; this.otp = otp;
    }

    @Override public SignupResult register(BusinessSignupCommand c) {
        String name = c.fullName() == null ? "" : c.fullName().strip();
        String phone = c.phone() == null ? "" : c.phone().replaceAll("[\\s().-]", "");
        String email = c.email() == null ? "" : c.email().strip().toLowerCase(Locale.ROOT);
        String type = c.accountType() == null ? "" : c.accountType().toUpperCase(Locale.ROOT);
        if (!Set.of("BUSINESS_OWNER", "INDIVIDUAL").contains(type)) throw new ApplicationException("Loại tài khoản không hợp lệ.");
        if (name.isBlank()) throw new ApplicationException("Nhập họ và tên.");
        if (!PHONE.matcher(phone).matches()) throw new ApplicationException("Số điện thoại chưa đúng, VD: 0912 345 678.");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new ApplicationException("Email chưa đúng, VD: ten@congty.vn.");
        if ("BUSINESS_OWNER".equals(type) && (c.companyName() == null || c.companyName().isBlank())) throw new ApplicationException("Nhập tên doanh nghiệp.");
        if ("BUSINESS_OWNER".equals(type) && !COMPANY_TYPES.contains(c.companyType())) throw new ApplicationException("Chọn loại hình doanh nghiệp.");
        if (!c.termsAccepted()) throw new ApplicationException("Bạn cần đồng ý với điều khoản sử dụng.");
        List<OtpChannel> channels = otp.channels(OtpFlow.BUSINESS_SIGNUP);
        if (channels.isEmpty()) throw new ApplicationException("Chưa cấu hình kênh gửi mã xác thực đăng ký");
        if (auth.countOtpRequests(OtpTarget.phone(phone), c.ip(), Instant.now().minus(Duration.ofMinutes(10))) >= 5)
            throw new ApplicationException("Đã vượt quá số lần yêu cầu mã xác thực, vui lòng thử lại sau");
        String code = otp.newCode();
        Instant now = Instant.now();
        long id = signups.createPending(c, phone, auth.hashPassword(code), now, now.plusSeconds(otp.ttlSeconds()));
        String exposed = null;
        for (OtpChannel channel : channels) {
            var target = channel == OtpChannel.EMAIL ? OtpTarget.email(email) : OtpTarget.phone(phone);
            String dev = otp.send(target, code, EmailTemplateCode.OTP_BUSINESS_SIGNUP, Map.of("fullName", name));
            if (dev != null) exposed = dev;
        }
        return new SignupResult(id, (int) otp.ttlSeconds(), channels, exposed);
    }

    @Override public com.unou.application.dto.result.SignupCompletionResult confirm(long signupId, String code) {
        if (code == null || !code.matches("[0-9]{6}")) throw new ApplicationException("Nhập đủ 6 số.");
        return signups.confirm(signupId, code, Instant.now());
    }
}
