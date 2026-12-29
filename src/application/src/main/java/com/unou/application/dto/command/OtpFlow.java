package com.unou.application.dto.command;

/**
 * Các luồng dùng OTP. Mỗi luồng cấu hình kênh riêng ở {@code auth.otp.channels.<luồng>}
 * (customer, admin, business-signup). Thêm luồng mới: thêm hằng ở đây + dòng cấu hình.
 */
public enum OtpFlow {
    CUSTOMER("customer"), ADMIN("admin"), BUSINESS_SIGNUP("business-signup");

    private final String configKey;

    OtpFlow(String configKey) { this.configKey = configKey; }

    /** Khóa dưới {@code auth.otp.channels}. */
    public String configKey() { return configKey; }
}
