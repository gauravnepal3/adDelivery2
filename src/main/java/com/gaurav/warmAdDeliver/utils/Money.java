package com.gaurav.warmAdDeliver.utils;

import java.math.BigDecimal;

public class Money {
    public static long toCents(BigDecimal bd) {
        return bd.movePointRight(2).longValueExact();
    }

    public static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}