package com.odap.service;

import com.odap.util.CurrencyUtil;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

class BankingServiceTest {

    @Test
    void testCurrencyAndFormat() {
        assertTrue(CurrencyUtil.format(12450).contains("₹") || CurrencyUtil.format(12450).contains("INR"));
    }

    @Test
    void testLoanMonthlyPaymentCalculation() {
        LoanService loanSvc = new LoanService();
        BigDecimal payment = loanSvc.calculateMonthlyPayment(new BigDecimal("100000"), 12, new BigDecimal("10.5"));
        // For 100000 at 10.5% over 12 months, payment should be around 8885-8886
        assertTrue(payment.compareTo(new BigDecimal("8800")) > 0);
        assertTrue(payment.compareTo(new BigDecimal("9000")) < 0);
    }

    @Test
    void testRateLimitingBlockMultipleFailures() {
        assertFalse(com.odap.util.ErrorHandler.isLoginLocked("testuser"));
        for (int i = 0; i < 6; i++) {
            com.odap.util.ErrorHandler.recordFailedLogin("testuser");
        }
        assertTrue(com.odap.util.ErrorHandler.isLoginLocked("testuser"));
    }

    @Test
    void testRateLimitingResetClearsLock() {
        for (int i = 0; i < 6; i++) {
            com.odap.util.ErrorHandler.recordFailedLogin("resetuser");
        }
        com.odap.util.ErrorHandler.resetFailedLogins("resetuser");
        assertFalse(com.odap.util.ErrorHandler.isLoginLocked("resetuser"));
    }
}
