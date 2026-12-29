package com.unou.application.port.in;

import com.unou.application.dto.command.EmailCommands.QueueEmail;
import com.unou.application.dto.command.EmailCommands.QueueTemplatedEmail;

/**
 * Gửi email qua hàng đợi sys_notification (channel = EMAIL).
 * <ul>
 *   <li>{@code queue*}: chỉ xếp hàng, bộ quét định kỳ gửi đi — dùng cho email không gấp.</li>
 *   <li>{@code send*Now}: lưu rồi gửi ngay trong request — dùng cho OTP, email cần tới liền.
 *       Gửi lỗi không ném exception: email quay về hàng đợi để thử lại.</li>
 * </ul>
 */
public interface EmailUseCase {
    /** Xếp email vào hàng đợi; trả về id sys_notification. */
    long queue(QueueEmail command);

    /** Dựng email từ mẫu rồi xếp vào hàng đợi; trả về id sys_notification. */
    long queueTemplate(QueueTemplatedEmail command);

    /** Lưu và gửi ngay; trả về id sys_notification. */
    long sendNow(QueueEmail command);

    /** Dựng từ mẫu, lưu và gửi ngay; trả về id sys_notification. */
    long sendTemplateNow(QueueTemplatedEmail command);

    /** Gửi tối đa {@code limit} email đến hạn; trả về số email gửi thành công. */
    int dispatchDue(int limit);
}
