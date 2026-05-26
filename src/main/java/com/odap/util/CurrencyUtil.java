package com.odap.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtil {
    // Indian Rupee formatting with proper lakh/crore notation
    private static final NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public static String format(BigDecimal amount) {
        if (amount == null) amount = BigDecimal.ZERO;
        return fmt.format(amount);
    }

    public static String formatShort(BigDecimal amount) {
        if (amount == null) amount = BigDecimal.ZERO;
        return "₹" + String.format("%,.2f", amount);
    }

    // Convenience overloads for legacy double usage during migration
    public static String format(double amount) {
        return format(BigDecimal.valueOf(amount));
    }

    public static String formatShort(double amount) {
        return formatShort(BigDecimal.valueOf(amount));
    }
}
