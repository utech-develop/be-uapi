package com.unou.infrastructure.external.email;

import com.unou.application.exception.ApplicationException;
import com.unou.application.port.out.EmailSenderPort;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * Gửi email qua SMTP. JavaMailSender chỉ được Spring Boot tạo khi có {@code spring.mail.host}.
 * Chưa cấu hình SMTP: profile dev chỉ ghi log (không gửi thật), môi trường khác báo lỗi để email được thử lại.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SmtpEmailSenderAdapter implements EmailSenderPort {
    private final ObjectProvider<JavaMailSender> mailSender;
    private final Environment environment;

    @Override
    public String send(EmailMessage message) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            if (Arrays.asList(environment.getActiveProfiles()).contains("dev")) {
                log.info("[DEV] Chưa cấu hình SMTP, bỏ qua gửi email tới {} - tiêu đề: {}", mask(message.to()), message.subject());
                return "dev-not-sent";
            }
            throw new ApplicationException("Chưa cấu hình máy chủ gửi email (SMTP)");
        }
        try {
            MimeMessage mime = sender.createMimeMessage();
            var helper = new MimeMessageHelper(mime, false, StandardCharsets.UTF_8.name());
            String from = environment.getProperty("email.from", "");
            if (from.isBlank()) from = environment.getProperty("spring.mail.username", "");
            if (from.isBlank()) throw new ApplicationException("Chưa cấu hình địa chỉ gửi email (email.from)");
            String fromName = environment.getProperty("email.from-name", "");
            if (fromName.isBlank()) helper.setFrom(from); else helper.setFrom(from, fromName);
            String replyTo = environment.getProperty("email.reply-to", "");
            if (!replyTo.isBlank()) helper.setReplyTo(replyTo);
            helper.setTo(message.to());
            helper.setSubject(message.subject());
            helper.setText(message.htmlBody(), true);
            sender.send(mime);
            return mime.getMessageID();
        } catch (MessagingException | UnsupportedEncodingException | MailException e) {
            log.warn("Gửi email tới {} thất bại: {}", mask(message.to()), e.getMessage());
            throw new ApplicationException("Gửi email thất bại: " + e.getMessage(), e);
        }
    }

    /** a***@domain.com — không log nguyên địa chỉ email. */
    private static String mask(String email) {
        int at = email == null ? -1 : email.indexOf('@');
        if (at <= 0) return "***";
        return email.charAt(0) + "***" + email.substring(at);
    }
}
