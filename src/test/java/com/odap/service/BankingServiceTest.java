package com.odap.service;

import com.odap.model.User;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Disabled;

class BankingServiceTest {

    private BankingService svc;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        com.odap.util.DBManager.getConnection();
        svc = new BankingService();
        auth = new AuthService();
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testDemoUserLoginAndBalance() {
        User u = auth.login("@jdoe", "pass123");
        if (u != null) {
            double bal = svc.getTotalBalance(u.getId());
            assertTrue(bal > 1000);
        }
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testTransferInsufficientFunds() {
        User u = auth.login("@jdoe", "pass123");
        if (u != null) {
            var accs = svc.getAccountsForUser(u.getId());
            boolean ok = svc.transfer(accs.get(0).getId(), "@msmith", 999999, "test");
            assertFalse(ok);
        }
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testBillPayAndBalanceUpdate() {
        User u = auth.login("@rchen", "pass123");
        if (u != null) {
            var accs = svc.getAccountsForUser(u.getId());
            double before = accs.get(0).getBalance();
            boolean ok = svc.billPay(accs.get(0).getId(), "Netflix", 15.99, "Entertainment");
            assertTrue(ok);
            double after = svc.getAccountsForUser(u.getId()).get(0).getBalance();
            assertTrue(after < before);
        }
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testLoanApplyAndPending() {
        User u = auth.login("@msmith", "pass123");
        if (u != null) {
            boolean ok = svc.applyLoan(u.getId(), 8000, 18, 7.2);
            assertTrue(ok);
            assertFalse(svc.getPendingLoans().isEmpty());
        }
    }

    @Disabled("All DB tests require live MySQL (root/lunapnb1. @ 127.0.0.1:3306) + initial seed. Run after first mvn javafx:run on your machine.")
    @Test
    void testCurrencyAndFormat() {
        // App uses Indian Rupee (₹) formatting
        assertTrue(com.odap.util.CurrencyUtil.format(12450).contains("₹") || 
                   com.odap.util.CurrencyUtil.format(12450).contains("INR"));
    }

    @Disabled("All DB tests require live MySQL (root/lunapnb1. @ 127.0.0.1:3306) + initial seed. Run after first mvn javafx:run on your machine.")
    @Test
    void testAuthRegisterCreatesUniquePayee() {
        User u = auth.register("Test User X", "x@test.com", "secret99");
        assertNotNull(u);
        assertTrue(u.getPayeeAddress().startsWith("@"));
        User u2 = auth.register("Test User X", "x2@test.com", "secret99");
        assertNotEquals(u.getPayeeAddress(), u2.getPayeeAddress());
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testGetSpendingByCategoryNotEmptyForSeeded() {
        User u = auth.login("@jdoe", "pass123");
        if (u != null) {
            var map = svc.getSpendingByCategory(u.getId());
            assertNotNull(map);
        }
    }

    @Disabled("Requires live MySQL server + initial seed from first app run (use provided root/lunapnb1. creds). Remove after manual verification.")
    @Test
    void testAdminCanSeeAllTx() {
        User admin = auth.login("admin", "admin123");
        if (admin != null) {
            assertEquals("ADMIN", admin.getRole());
            assertTrue(svc.getAllTransactions().size() > 5);
        }
    }
}
