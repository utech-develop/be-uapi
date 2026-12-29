package com.unou.application.dto.command;

import com.unou.application.exception.ApplicationException;
import java.util.Locale;
import java.util.regex.Pattern;

/** Nơi nhận OTP: số điện thoại (SMS) hoặc email. Địa chỉ đã được chuẩn hoá. */
public record OtpTarget(OtpChannel channel, String address) {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{9,15}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /** Đúng một trong hai: phone hoặc email. */
    public static OtpTarget of(String phone, String email) {
        boolean hasPhone = phone != null && !phone.isBlank();
        boolean hasEmail = email != null && !email.isBlank();
        if (hasPhone == hasEmail) throw new ApplicationException("Nhập số điện thoại hoặc email");
        return hasPhone ? phone(phone) : email(email);
    }

    public static OtpTarget phone(String phone) {
        String value = phone == null ? "" : phone.strip();
        if (!PHONE.matcher(value).matches()) throw new ApplicationException("Số điện thoại không hợp lệ");
        return new OtpTarget(OtpChannel.SMS, value);
    }

    public static OtpTarget email(String email) {
        String value = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 200 || !EMAIL.matcher(value).matches()) throw new ApplicationException("Email không hợp lệ");
        return new OtpTarget(OtpChannel.EMAIL, value);
    }

    public boolean isEmail() { return channel == OtpChannel.EMAIL; }
}
