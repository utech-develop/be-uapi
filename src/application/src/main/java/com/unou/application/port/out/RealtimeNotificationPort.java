package com.unou.application.port.out;

/**
 * Đẩy sự kiện realtime tới mọi kết nối đang mở của một tài khoản (SignalR hub {@code /hubs/notifications}).
 * Nếu đang trong giao dịch, bản cài đặt phải chờ commit xong mới gửi; gửi thất bại không được làm hỏng nghiệp vụ.
 */
public interface RealtimeNotificationPort {
    /**
     * @param method  tên phương thức client đăng ký bằng {@code connection.on(method, ...)}
     * @param payload đối tượng được serialize thành JSON làm tham số duy nhất
     */
    void sendToUser(long userId, String method, Object payload);
}
