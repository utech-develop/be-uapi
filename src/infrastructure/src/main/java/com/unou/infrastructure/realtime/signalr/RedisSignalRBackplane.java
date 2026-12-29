package com.unou.infrastructure.realtime.signalr;

import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Backplane qua Redis pub/sub: mọi instance cùng subscribe một kênh, instance nào giữ kết nối của
 * tài khoản thì gửi. Bật khi chạy nhiều instance: {@code realtime.signalr.backplane=redis}.
 * Tin pub/sub không được lưu lại; client mất kết nối lúc đó sẽ lấy lại qua REST khi kết nối lại.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "realtime.signalr", name = "backplane", havingValue = "redis")
class RedisSignalRBackplane implements SignalRBackplane, MessageListener {
    private final StringRedisTemplate redis;
    private final SignalRConnectionRegistry registry;
    private final String channel;

    RedisSignalRBackplane(StringRedisTemplate redis, SignalRConnectionRegistry registry,
                          @Value("${realtime.signalr.redis-channel:unou:signalr:notifications}") String channel) {
        this.redis = redis;
        this.registry = registry;
        this.channel = channel;
    }

    /** Khung tin: "{userId}\n{frame SignalR}". */
    @Override
    public void publish(long userId, String frame) {
        redis.convertAndSend(channel, userId + "\n" + frame);
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        int newline = body.indexOf('\n');
        if (newline <= 0) return;
        try {
            registry.sendToUser(Long.parseLong(body.substring(0, newline)), body.substring(newline + 1));
        } catch (NumberFormatException e) {
            log.warn("Bỏ qua tin backplane SignalR sai định dạng");
        }
    }

    @Bean
    RedisMessageListenerContainer signalRRedisListenerContainer(RedisConnectionFactory connectionFactory) {
        var container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(this, new ChannelTopic(channel));
        return container;
    }
}
