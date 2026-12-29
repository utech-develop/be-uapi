package com.unou.application.usecase;

import com.unou.application.dto.command.EmailCategory;
import com.unou.application.dto.command.EmailCommands.QueueEmail;
import com.unou.application.dto.command.EmailCommands.QueueTemplatedEmail;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.in.EmailUseCase;
import com.unou.application.port.out.EmailOutboxPort;
import com.unou.application.port.out.EmailOutboxPort.OutgoingEmail;
import com.unou.application.port.out.EmailOutboxPort.QueuedEmail;
import com.unou.application.port.out.EmailSenderPort;
import com.unou.application.port.out.EmailSenderPort.EmailMessage;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailService implements EmailUseCase {
    /**
     * @param maxAttempts  số lần gửi tối đa trước khi đánh dấu FAILED
     * @param retryDelay   thời gian chờ cơ sở giữa các lần thử (nhân theo số lần đã thử)
     * @param stuckTimeout email kẹt ở SENDING quá thời gian này được nhận lại (instance chết giữa chừng)
     */
    public record Settings(int maxAttempts, Duration retryDelay, Duration stuckTimeout) {
        public Settings {
            if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be >= 1");
        }
    }

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern VARIABLE = Pattern.compile("\\{\\{\\s*([A-Za-z0-9_.]+)\\s*}}");
    private static final int MAX_EMAIL = 200;
    private static final int MAX_SUBJECT = 200;
    private static final int MAX_ERROR = 500;

    private final EmailOutboxPort outbox;
    private final EmailSenderPort sender;
    private final Settings settings;
    private final Clock clock;

    public EmailService(EmailOutboxPort outbox, EmailSenderPort sender, Settings settings, Clock clock) {
        this.outbox = outbox;
        this.sender = sender;
        this.settings = settings;
        this.clock = clock;
    }

    @Override
    public long queue(QueueEmail c) { return store(c, false).id(); }

    @Override
    public long queueTemplate(QueueTemplatedEmail c) { return store(c, false).id(); }

    @Override
    public long sendNow(QueueEmail c) {
        QueuedEmail email = store(c, true);
        deliver(email);
        return email.id();
    }

    @Override
    public long sendTemplateNow(QueueTemplatedEmail c) {
        QueuedEmail email = store(c, true);
        deliver(email);
        return email.id();
    }

    @Override
    public int dispatchDue(int limit) {
        if (limit <= 0) return 0;
        Instant now = clock.instant();
        int sent = 0;
        for (QueuedEmail email : outbox.claimDue(now, now.minus(settings.stuckTimeout()), limit)) {
            if (deliver(email)) sent++;
        }
        return sent;
    }

    /** Gửi một email đã nhận; lỗi thì hẹn thử lại hoặc đánh dấu FAILED. */
    private boolean deliver(QueuedEmail email) {
        try {
            String messageId = sender.send(new EmailMessage(email.to(), email.subject(), email.htmlBody()));
            outbox.markSent(email.id(), messageId, clock.instant());
            return true;
        } catch (RuntimeException e) {
            String error = truncate(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage(), MAX_ERROR);
            if (email.attempts() >= settings.maxAttempts()) {
                outbox.markFailed(email.id(), error);
            } else {
                outbox.markRetry(email.id(), error, clock.instant().plus(settings.retryDelay().multipliedBy(email.attempts())));
            }
            return false;
        }
    }

    private QueuedEmail store(QueueEmail c, boolean immediately) {
        return enqueue(c.to(), c.subject(), c.htmlBody(), c.category(), null, c.userId(), c.companyId(),
                c.linkUrl(), c.refType(), c.refId(), c.scheduledAt(), immediately);
    }

    private QueuedEmail store(QueueTemplatedEmail c, boolean immediately) {
        if (isBlank(c.templateCode())) throw new ApplicationException("Thiếu mã mẫu email");
        var template = outbox.findActiveTemplate(c.templateCode().trim())
                .orElseThrow(() -> new ApplicationException("Không tìm thấy mẫu email đang hoạt động: " + c.templateCode()));
        Map<String, String> vars = c.variables() == null ? Map.of() : c.variables();
        String subject = render(template.subject(), vars, false);
        String body = render(template.body(), vars, true);
        return enqueue(c.to(), subject, body, c.category(), template.id(), c.userId(), c.companyId(),
                c.linkUrl(), c.refType(), c.refId(), c.scheduledAt(), immediately);
    }

    private QueuedEmail enqueue(String to, String subject, String body, EmailCategory category, Long templateId,
                                Long userId, Long companyId, String linkUrl, String refType, Long refId,
                                Instant scheduledAt, boolean immediately) {
        String recipient = to == null ? null : to.trim();
        if (isBlank(recipient) || recipient.length() > MAX_EMAIL || !EMAIL.matcher(recipient).matches())
            throw new ApplicationException("Địa chỉ email người nhận không hợp lệ");
        if (isBlank(subject)) throw new ApplicationException("Thiếu tiêu đề email");
        if (subject.length() > MAX_SUBJECT) throw new ApplicationException("Tiêu đề email tối đa " + MAX_SUBJECT + " ký tự");
        if (isBlank(body)) throw new ApplicationException("Thiếu nội dung email");
        var outgoing = new OutgoingEmail(recipient, subject.trim(), body,
                category == null ? EmailCategory.SYSTEM : category, templateId, userId, companyId,
                linkUrl, refType, refId, scheduledAt == null ? clock.instant() : scheduledAt, immediately);
        long id = outbox.enqueue(outgoing);
        return new QueuedEmail(id, outgoing.to(), outgoing.subject(), outgoing.htmlBody(), immediately ? 1 : 0);
    }

    /** Thay {{bien}} bằng giá trị; thiếu biến thì báo lỗi để không gửi email hỏng. */
    static String render(String text, Map<String, String> vars, boolean escapeHtml) {
        if (text == null) return null;
        Matcher m = VARIABLE.matcher(text);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String name = m.group(1);
            String value = vars.get(name);
            if (value == null) throw new ApplicationException("Thiếu giá trị cho biến '" + name + "' của mẫu email");
            m.appendReplacement(out, Matcher.quoteReplacement(escapeHtml ? escapeHtml(value) : value));
        }
        m.appendTail(out);
        return out.toString();
    }

    private static String escapeHtml(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '&' -> b.append("&amp;");
                case '<' -> b.append("&lt;");
                case '>' -> b.append("&gt;");
                case '"' -> b.append("&quot;");
                case '\'' -> b.append("&#39;");
                default -> b.append(ch);
            }
        }
        return b.toString();
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static String truncate(String s, int max) { return s.length() <= max ? s : s.substring(0, max); }
}
