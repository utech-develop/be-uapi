package com.unou.application.usecase;

import com.unou.application.dto.command.OrganizationCommands.*;
import com.unou.application.exception.ApplicationException;
import com.unou.domain.service.OrderPrice;
import com.unou.domain.service.Workday;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class OrganizationTest {
    @Test void credits() {
        var start = LocalTime.of(8, 0);
        var end = LocalTime.of(17, 30);
        assertEquals("X", Workday.calculate(start, end, 90, 10, start.plusMinutes(10), end).mark());
        assertEquals("M", Workday.calculate(start, end, 90, 10, start.plusMinutes(11), end.plusMinutes(11)).mark());
        assertEquals("H", Workday.calculate(start, end, 90, 10, start, start.plusHours(4)).mark());
        assertEquals("V", Workday.calculate(start, end, 90, 10, start, start.plusHours(3)).mark());
    }

    @Test void invalidPolicy() {
        var service = new OrganizationAttendanceService(null);
        assertThrows(ApplicationException.class, () -> service.changePolicy(1,
                new PolicyForm(LocalTime.NOON, LocalTime.MIDNIGHT, 0, 0, "1", BigDecimal.ONE)));
        assertThrows(ApplicationException.class, () -> service.changePolicy(1,
                new PolicyForm(LocalTime.MIN, LocalTime.NOON, 0, 0, "1,1", BigDecimal.ONE)));
    }

    @Test void invalidSchedule() {
        var service = new OrganizationStaffService(null);
        var now = OffsetDateTime.now();
        assertThrows(ApplicationException.class, () -> service.assign(1,
                new Assignment(1L, "SHIFT", "A", now, now, null, null)));
        assertThrows(ApplicationException.class, () -> service.assign(1,
                new Assignment(1L, "EVENT", "A", now, now.plusHours(1), null, null)));
    }

    @Test void rejectMixedPurchase() {
        assertThrows(ApplicationException.class, () -> new OrganizationBillingService(null, null)
                .order(1, new Purchase("CARD", 1L, "MONTH", 1)));
    }

    @Test void vatRoundsOnceAndNeverWraps() {
        assertEquals(new OrderPrice(105, 11, 116), OrderPrice.quote(35, 3, BigDecimal.TEN));
        assertThrows(ArithmeticException.class, () -> OrderPrice.quote(Long.MAX_VALUE, 2, BigDecimal.TEN));
    }
}
