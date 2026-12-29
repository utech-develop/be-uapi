package com.unou.application.port.out;

/** Cổng gửi email thực tế (SMTP, dịch vụ email...). */
public interface EmailSenderPort {
    record EmailMessage(String to, String subject, String htmlBody) {}

    /** Gửi email; trả về mã tin nhắn của nhà cung cấp (có thể null). Lỗi gửi ném RuntimeException. */
    String send(EmailMessage message);
}
