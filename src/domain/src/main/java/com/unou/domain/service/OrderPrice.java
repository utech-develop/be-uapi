package com.unou.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record OrderPrice(long amount, long vat, long total) {
    public static OrderPrice quote(long unitPrice, int quantity, BigDecimal rate) {
        if (quantity <= 0 || unitPrice < 0 || rate.signum() < 0 || rate.compareTo(BigDecimal.valueOf(100)) >= 0)
            throw new IllegalArgumentException("Invalid price");
        long amount = Math.multiplyExact(unitPrice, quantity);
        long vat = BigDecimal.valueOf(amount).multiply(rate).movePointLeft(2)
                .setScale(0, RoundingMode.HALF_UP).longValueExact();
        return new OrderPrice(amount, vat, Math.addExact(amount, vat));
    }
}
