package com.unou.application.usecase;

import static org.junit.jupiter.api.Assertions.*;

import com.unou.application.dto.command.EmailCategory;
import com.unou.application.dto.command.EmailCommands.QueueEmail;
import com.unou.application.dto.command.EmailCommands.QueueTemplatedEmail;
import com.unou.application.exception.ApplicationException;
import com.unou.application.port.out.EmailOutboxPort;
import com.unou.application.port.out.EmailSenderPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmailServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-25T00:00:00Z");

    private FakeOutbox outbox;
    private List<EmailSenderPort.EmailMessage> sent;
    private boolean senderFails;
    private EmailService service;

    @BeforeEach void setUp() {
        outbox = new FakeOutbox();
        sent = new ArrayList<>();
        senderFails = false;
        EmailSenderPort sender = m -> {
            if (senderFails) throw new IllegalStateException("SMTP down");
            sent.add(m);
            return "msg-" + sent.size();
        };
        service = new EmailService(outbox, sender,
                new EmailService.Settings(3, Duration.ofSeconds(60), Duration.ofMinutes(10)),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test void queuesEmailWithDefaultsAndSendsIt() {
        long id = service.queue(QueueEmail.of(" an@example.com ", "Xin chào", "<p>Hi</p>", null));

        var row = outbox.rows.get(id);
        assertEquals("an@example.com", row.email.to());
        assertEquals(EmailCategory.SYSTEM, row.email.category());
        assertEquals(NOW, row.email.scheduledAt());

        assertEquals(1, service.dispatchDue(10));
        assertEquals("SENT", row.status);
        assertEquals("msg-1", row.providerMessageId);
        assertEquals("Xin chào", sent.get(0).subject());
    }

    @Test void rejectsInvalidRecipient() {
        assertThrows(ApplicationException.class,
                () -> service.queue(QueueEmail.of("not-an-email", "S", "B", EmailCategory.SYSTEM)));
        assertTrue(outbox.rows.isEmpty());
    }

    @Test void rendersTemplateAndEscapesHtmlInBody() {
        outbox.template = new EmailOutboxPort.EmailTemplate(7, "WELCOME", "Chào {{name}}", "<b>{{ name }}</b>");
        long id = service.queueTemplate(QueueTemplatedEmail.of("an@example.com", "WELCOME",
                Map.of("name", "<An & Co>"), EmailCategory.SYSTEM));

        var row = outbox.rows.get(id).email;
        assertEquals("Chào <An & Co>", row.subject());
        assertEquals("<b>&lt;An &amp; Co&gt;</b>", row.htmlBody());
        assertEquals(7L, row.templateId());
    }

    @Test void missingTemplateVariableFails() {
        outbox.template = new EmailOutboxPort.EmailTemplate(7, "WELCOME", "Chào {{name}}", "Mã {{code}}");
        assertThrows(ApplicationException.class, () -> service.queueTemplate(
                QueueTemplatedEmail.of("an@example.com", "WELCOME", Map.of("name", "An"), EmailCategory.SYSTEM)));
    }

    @Test void unknownTemplateFails() {
        assertThrows(ApplicationException.class, () -> service.queueTemplate(
                QueueTemplatedEmail.of("an@example.com", "NOPE", Map.of(), EmailCategory.SYSTEM)));
    }

    @Test void retriesWithBackoffThenMarksFailed() {
        long id = service.queue(QueueEmail.of("an@example.com", "S", "B", EmailCategory.SYSTEM));
        senderFails = true;

        assertEquals(0, service.dispatchDue(10));
        var row = outbox.rows.get(id);
        assertEquals("QUEUED", row.status);
        assertEquals(NOW.plusSeconds(60), row.email.scheduledAt());
        assertEquals("SMTP down", row.error);

        service.dispatchDue(10);
        assertEquals(NOW.plusSeconds(120), row.email.scheduledAt());

        service.dispatchDue(10);
        assertEquals("FAILED", row.status);
        assertEquals(3, row.attempts);
    }

    @Test void sendTemplateNowSendsWithinTheCall() {
        outbox.template = new EmailOutboxPort.EmailTemplate(9, "OTP_LOGIN", "Mã {{code}}", "<p>{{code}}</p>");
        long id = service.sendTemplateNow(QueueTemplatedEmail.of("an@example.com", "OTP_LOGIN",
                Map.of("code", "123456"), EmailCategory.SYSTEM));

        assertEquals("SENT", outbox.rows.get(id).status);
        assertEquals("Mã 123456", sent.get(0).subject());
        assertEquals(0, service.dispatchDue(10), "scheduler must not resend it");
    }

    @Test void sendNowFailureIsQueuedForRetryWithoutThrowing() {
        senderFails = true;
        long id = service.sendNow(QueueEmail.of("an@example.com", "S", "B", EmailCategory.SYSTEM));

        var row = outbox.rows.get(id);
        assertEquals("QUEUED", row.status);
        assertEquals(1, row.attempts);
        assertEquals(NOW.plusSeconds(60), row.email.scheduledAt());
    }

    /** In-memory outbox; claimDue ignores time so tests can drive retries directly. */
    private static final class FakeOutbox implements EmailOutboxPort {
        static final class Row {
            OutgoingEmail email; String status = "QUEUED"; int attempts; String error; String providerMessageId;
        }
        final Map<Long, Row> rows = new HashMap<>();
        EmailTemplate template;
        long seq;

        @Override public long enqueue(OutgoingEmail email) {
            var r = new Row(); r.email = email;
            if (email.sendImmediately()) { r.status = "SENDING"; r.attempts = 1; }
            rows.put(++seq, r); return seq;
        }
        @Override public Optional<EmailTemplate> findActiveTemplate(String code) {
            return template != null && template.code().equals(code) ? Optional.of(template) : Optional.empty();
        }
        @Override public List<QueuedEmail> claimDue(Instant now, Instant stuckBefore, int limit) {
            List<QueuedEmail> out = new ArrayList<>();
            rows.forEach((id, r) -> {
                if (!"QUEUED".equals(r.status) || out.size() >= limit) return;
                r.status = "SENDING"; r.attempts++;
                out.add(new QueuedEmail(id, r.email.to(), r.email.subject(), r.email.htmlBody(), r.attempts));
            });
            return out;
        }
        @Override public void markSent(long id, String providerMessageId, Instant sentAt) {
            var r = rows.get(id); r.status = "SENT"; r.providerMessageId = providerMessageId;
        }
        @Override public void markRetry(long id, String error, Instant nextAttemptAt) {
            var r = rows.get(id); r.status = "QUEUED"; r.error = error;
            var e = r.email;
            r.email = new OutgoingEmail(e.to(), e.subject(), e.htmlBody(), e.category(), e.templateId(), e.userId(),
                    e.companyId(), e.linkUrl(), e.refType(), e.refId(), nextAttemptAt, e.sendImmediately());
        }
        @Override public void markFailed(long id, String error) {
            var r = rows.get(id); r.status = "FAILED"; r.error = error;
        }
    }
}
