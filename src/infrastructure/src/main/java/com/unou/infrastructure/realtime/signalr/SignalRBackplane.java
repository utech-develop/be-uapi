package com.unou.infrastructure.realtime.signalr;

/**
 * Chuyển khung tin SignalR tới kết nối của tài khoản, dù kết nối đang mở ở instance nào.
 * Chọn bằng {@code realtime.signalr.backplane}: {@code local} (mặc định, 1 instance) hoặc {@code redis}.
 */
interface SignalRBackplane {
    void publish(long userId, String frame);
}
