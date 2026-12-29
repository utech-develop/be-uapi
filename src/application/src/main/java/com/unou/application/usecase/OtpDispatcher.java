package com.unou.application.usecase;

import com.unou.application.dto.command.EmailCategory;
import com.unou.application.dto.command.EmailCommands.QueueTemplatedEmail;
import com.unou.application.dto.command.OtpChannel;
import com.unou.application.dto.command.OtpFlow;
import com.unou.application.dto.command.OtpTarget;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.EmailUseCase;
import com.unou.application.port.out.OtpDeliveryPort;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dùng chung cho mọi luồng OTP: sinh mã, kiểm tra kênh được bật cho luồng, gửi mã qua SMS hoặc email.
 * Email OTP được gửi ngay (không chờ bộ quét) theo mẫu sys_notification_template.
 */
public class OtpDispatcher {
    /**
     * @param channels   kênh bật cho từng luồng
     * @param ttl        thời hạn mã
     * @param exposeCode trả mã trong response (chỉ dùng ở dev)
     */
    public record Policy(Map<OtpFlow, Set<OtpChannel>> channels, Duration ttl, boolean exposeCode) {
        public Set<OtpChannel> channels(OtpFlow flow) {
            Set<OtpChannel> set = channels.get(flow);
            return set == null || set.isEmpty() ? Set.of() : EnumSet.copyOf(set);
        }
    }

    private final OtpDeliveryPort sms;
    private final EmailUseCase email;
    private final Policy policy;
    private final SecureRandom random = new SecureRandom();

    public OtpDispatcher(OtpDeliveryPort sms, EmailUseCase email, Policy policy) {
        this.sms = sms;
        this.email = email;
        this.policy = policy;
    }

    public long ttlSeconds() { return policy.ttl().toSeconds(); }

    /** Kênh của luồng theo thứ tự cố định (SMS trước EMAIL). */
    public List<OtpChannel> channels(OtpFlow flow) { return List.copyOf(policy.channels(flow)); }

    public void requireEnabled(OtpFlow flow, OtpChannel channel) {
        if (!policy.channels(flow).contains(channel))
            throw new ApplicationException(channel == OtpChannel.EMAIL
                    ? "Chưa hỗ trợ nhận mã xác thực qua email"
                    : "Chưa hỗ trợ nhận mã xác thực qua số điện thoại");
    }

    public String newCode() { return "%06d".formatted(random.nextInt(1_000_000)); }

    /**
     * Gửi mã tới {@code target}. Email dựng từ {@code emailTemplate}; biến {@code code} và {@code minutes}
     * được thêm tự động, {@code variables} là biến riêng của mẫu.
     *
     * @return mã OTP nếu đang bật trả mã cho dev, ngược lại null
     */
    public String send(OtpTarget target, String code, String emailTemplate, Map<String, String> variables) {
        if (target.channel() == OtpChannel.SMS) return sms.send(target.address(), code);
        Map<String, String> vars = new HashMap<>(variables == null ? Map.of() : variables);
        vars.put("code", code);
        vars.put("minutes", String.valueOf(Math.max(1, policy.ttl().toMinutes())));
        email.sendTemplateNow(QueueTemplatedEmail.of(target.address(), emailTemplate, vars, EmailCategory.SYSTEM));
        return policy.exposeCode() ? code : null;
    }
}
