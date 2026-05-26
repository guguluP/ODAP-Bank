package com.odap.util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private ValidationUtil() {}

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PAYEE_PATTERN = Pattern.compile("^@[a-z0-9]+$");
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    public static String sanitize(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("[\\x00-\\x1F\\x7F]", "");
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPayeeAddress(String payee) {
        if (payee == null || payee.trim().isEmpty()) return false;
        return PAYEE_PATTERN.matcher(payee.trim().toLowerCase()).matches();
    }

    public static boolean isValidAmount(java.math.BigDecimal amount) {
        if (amount == null) return false;
        return amount.compareTo(java.math.BigDecimal.ZERO) > 0 &&
               amount.compareTo(new java.math.BigDecimal("999999999999.99")) < 0;
    }

    public static String validateDescription(String desc) {
        if (desc == null) return "";
        String sanitized = sanitize(desc);
        if (sanitized != null && sanitized.length() > MAX_DESCRIPTION_LENGTH) {
            sanitized = sanitized.substring(0, MAX_DESCRIPTION_LENGTH);
        }
        return sanitized != null ? sanitized : "";
    }
}