package com.odap.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public final class ErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);
    
    private static final Map<String, LoginAttempt> loginAttempts = new ConcurrentHashMap<>();
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_MINUTES = 15;

    private ErrorHandler() {}

    public static class LoginAttempt {
        private int failedCount;
        private LocalDateTime lastAttempt;
        private LocalDateTime lockoutUntil;

        public LoginAttempt() {
            this.failedCount = 0;
            this.lastAttempt = LocalDateTime.now();
        }

        public int getFailedCount() { return failedCount; }
        public LocalDateTime getLastAttempt() { return lastAttempt; }
        public LocalDateTime getLockoutUntil() { return lockoutUntil; }
        public void increment() { 
            failedCount++; 
            lastAttempt = LocalDateTime.now();
            if (failedCount >= MAX_FAILED_ATTEMPTS) {
                lockoutUntil = LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES);
            }
        }
        public boolean isLocked() {
            return lockoutUntil != null && lockoutUntil.isAfter(LocalDateTime.now());
        }
        public void reset() {
            failedCount = 0;
            lockoutUntil = null;
        }
    }

    public static LoginAttempt recordFailedLogin(String identifier) {
        LoginAttempt attempt = loginAttempts.computeIfAbsent(identifier, k -> new LoginAttempt());
        attempt.increment();
        log.warn("Failed login attempt #{} for: {}", attempt.getFailedCount(), maskIdentifier(identifier));
        return attempt;
    }

    public static void resetFailedLogins(String identifier) {
        loginAttempts.remove(identifier);
    }

    public static boolean isLoginLocked(String identifier) {
        LoginAttempt attempt = loginAttempts.get(identifier);
        return attempt != null && attempt.isLocked();
    }

    public static long getRemainingLockoutSeconds(String identifier) {
        LoginAttempt attempt = loginAttempts.get(identifier);
        if (attempt == null || !attempt.isLocked() || attempt.getLockoutUntil() == null) {
            return 0;
        }
        return java.time.Duration.between(LocalDateTime.now(), attempt.getLockoutUntil()).getSeconds();
    }

    private static String maskIdentifier(String identifier) {
        if (identifier == null) return "null";
        return identifier.length() > 2 ? identifier.substring(0, 2) + "***" : "***";
    }

    public static void handleException(String context, Exception e) {
        log.error("[{}] {}", context, e.getMessage(), e);
    }
}