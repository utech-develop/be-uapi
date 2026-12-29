package com.unou.bootstrap.config;

import com.unou.application.dto.command.OtpChannel;
import com.unou.application.dto.command.OtpFlow;
import com.unou.application.port.in.AppNotificationUseCase;
import com.unou.application.port.in.EmailUseCase;
import com.unou.application.port.out.AppNotificationPort;
import com.unou.application.port.out.EmailOutboxPort;
import com.unou.application.port.out.EmailSenderPort;
import com.unou.application.port.out.OtpDeliveryPort;
import com.unou.application.port.out.RealtimeNotificationPort;
import com.unou.application.usecase.AppNotificationService;
import com.unou.application.usecase.EmailService;
import com.unou.application.usecase.OtpDispatcher;
import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class NotificationUseCaseConfig {
    @Bean
    EmailUseCase emailUseCase(EmailOutboxPort outbox, EmailSenderPort sender, Environment env) {
        var settings = new EmailService.Settings(
                env.getProperty("email.dispatch.max-attempts", Integer.class, 5),
                Duration.ofSeconds(env.getProperty("email.dispatch.retry-delay-seconds", Long.class, 60L)),
                Duration.ofMinutes(env.getProperty("email.dispatch.stuck-timeout-minutes", Long.class, 10L)));
        return new EmailService(outbox, sender, settings, Clock.systemUTC());
    }

    @Bean
    AppNotificationUseCase appNotificationUseCase(AppNotificationPort notifications, RealtimeNotificationPort realtime) {
        return new AppNotificationService(notifications, realtime);
    }

    /** Kênh OTP từng luồng: auth.otp.channels.&lt;customer|admin|business-signup&gt; = SMS,EMAIL */
    @Bean
    OtpDispatcher otpDispatcher(OtpDeliveryPort sms, EmailUseCase email, Environment env) {
        Map<OtpFlow, Set<OtpChannel>> channels = new EnumMap<>(OtpFlow.class);
        for (OtpFlow flow : OtpFlow.values())
            channels.put(flow, parseChannels(env.getProperty("auth.otp.channels." + flow.configKey(), "SMS"), flow));
        boolean dev = Arrays.asList(env.getActiveProfiles()).contains("dev");
        var policy = new OtpDispatcher.Policy(channels,
                Duration.ofSeconds(env.getProperty("auth.otp.ttl-seconds", Long.class, 300L)),
                dev && env.getProperty("auth.otp.expose-code", Boolean.class, false));
        return new OtpDispatcher(sms, email, policy);
    }

    private static Set<OtpChannel> parseChannels(String value, OtpFlow flow) {
        Set<OtpChannel> set = EnumSet.noneOf(OtpChannel.class);
        for (String part : value.split(",")) {
            String name = part.strip().toUpperCase(Locale.ROOT);
            if (name.isEmpty()) continue;
            try { set.add(OtpChannel.valueOf(name)); }
            catch (IllegalArgumentException e) {
                throw new IllegalStateException("auth.otp.channels." + flow.configKey() + ": kênh không hợp lệ '" + part + "' (SMS, EMAIL)");
            }
        }
        return set;
    }
}
