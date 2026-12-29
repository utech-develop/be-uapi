package com.unou.application.dto.command;

/**
 * Mã mẫu email trong sys_notification_template (channel = EMAIL). Nội dung mẫu sửa trong DB,
 * không cần deploy lại. Thêm mẫu mới: thêm hằng ở đây + migration seed (hoặc insert qua admin).
 */
public final class EmailTemplateCode {
    private EmailTemplateCode() {}

    /** Biến: code, minutes. */
    public static final String OTP_LOGIN = "OTP_LOGIN";
    /** Biến: code, minutes. */
    public static final String OTP_REGISTER = "OTP_REGISTER";
    /** Biến: code, minutes, fullName. */
    public static final String OTP_BUSINESS_SIGNUP = "OTP_BUSINESS_SIGNUP";
}
