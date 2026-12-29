package com.unou.application.usecase;

import static org.junit.jupiter.api.Assertions.*;

import com.unou.application.dto.command.AppNotificationCommands.SendAppNotification;
import com.unou.application.dto.command.EmailCategory;
import com.unou.application.dto.result.SystemResults.Notification;
import com.unou.application.dto.result.SystemResults.UnreadCount;
import com.unou.application.exception.ApplicationException;
import com.unou.application.exception.ResourceNotFoundException;
import com.unou.application.port.out.AppNotificationPort;
import com.unou.application.port.out.RealtimeNotificationPort;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppNotificationServiceTest {
    private static final long USER = 7L;

    private FakeStore store;
    private List<Pushed> pushed;
    private AppNotificationService service;

    record Pushed(long userId, String method, Object payload) {}

    @BeforeEach
    void setUp() {
        store = new FakeStore();
        pushed = new ArrayList<>();
        RealtimeNotificationPort realtime = (userId, method, payload) -> pushed.add(new Pushed(userId, method, payload));
        service = new AppNotificationService(store, realtime);
    }

    @Test
    void sendStoresTrimmedNotificationAndPushesItWithUnreadCount() {
        Notification created = service.send(new SendAppNotification(USER, null, EmailCategory.BOOKING,
                "  Đơn mới ", "  Có đơn đặt tour mới  ", " ", null, null));

        assertEquals("Đơn mới", created.title());
        assertEquals("Có đơn đặt tour mới", created.body());
        assertNull(created.linkUrl());
        assertEquals(List.of(
                new Pushed(USER, "ReceiveNotification", created),
                new Pushed(USER, "UnreadCountChanged", new UnreadCount(1))), pushed);
    }

    @Test
    void sendRejectsBlankBodyAndUnknownUser() {
        assertThrows(ApplicationException.class, () -> service.send(
                new SendAppNotification(USER, null, EmailCategory.SYSTEM, null, "   ", null, null, null)));
        assertThrows(ResourceNotFoundException.class, () -> service.send(
                new SendAppNotification(999L, null, EmailCategory.SYSTEM, null, "Xin chào", null, null, null)));
        assertTrue(pushed.isEmpty());
        assertTrue(store.rows.isEmpty());
    }

    @Test
    void markReadPushesUnreadCountOnlyWhenFound() {
        Notification n = service.send(new SendAppNotification(USER, null, EmailCategory.EVENT, null, "A", null, null, null));
        pushed.clear();

        assertFalse(service.markRead(USER, 12345L));
        assertTrue(pushed.isEmpty());

        assertTrue(service.markRead(USER, n.id()));
        assertEquals(List.of(new Pushed(USER, "UnreadCountChanged", new UnreadCount(0))), pushed);
    }

    @Test
    void markAllReadPushesOnlyWhenSomethingChanged() {
        service.send(new SendAppNotification(USER, null, EmailCategory.EVENT, null, "A", null, null, null));
        service.send(new SendAppNotification(USER, null, EmailCategory.EVENT, null, "B", null, null, null));
        pushed.clear();

        assertEquals(2, service.markAllRead(USER));
        assertEquals(List.of(new Pushed(USER, "UnreadCountChanged", new UnreadCount(0))), pushed);

        pushed.clear();
        assertEquals(0, service.markAllRead(USER));
        assertTrue(pushed.isEmpty());
    }

    private static final class FakeStore implements AppNotificationPort {
        final List<Notification> rows = new ArrayList<>();

        @Override public Notification create(SendAppNotification c) {
            var n = new Notification(rows.size() + 1L, "APP", c.category().name(), c.title(), c.body(), c.linkUrl(), Instant.now(), null);
            rows.add(n);
            return n;
        }
        @Override public boolean userExists(long userId) { return userId == USER; }
        @Override public long unreadCount(long userId) { return rows.stream().filter(n -> n.readAt() == null).count(); }
        @Override public boolean markRead(long userId, long id) {
            for (int i = 0; i < rows.size(); i++) {
                var n = rows.get(i);
                if (n.id() == id) {
                    rows.set(i, new Notification(n.id(), n.channel(), n.category(), n.title(), n.body(), n.linkUrl(), n.createdAt(), Instant.now()));
                    return true;
                }
            }
            return false;
        }
        @Override public int markAllRead(long userId) {
            int changed = 0;
            for (var n : List.copyOf(rows)) if (n.readAt() == null && markRead(userId, n.id())) changed++;
            return changed;
        }
    }
}
