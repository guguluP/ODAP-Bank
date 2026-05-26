package com.odap.service;

import com.odap.dao.*;
import com.odap.model.*;
import com.odap.util.DBManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class BankingService {
    private static final Logger log = LoggerFactory.getLogger(BankingService.class);
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO txDAO = new TransactionDAO();
    private final UserDAO userDAO = new UserDAO();
    private final LoanDAO loanDAO = new LoanDAO();
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public boolean transfer(int fromAccountId, String toPayeeOrAccount, BigDecimal amount, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        java.util.Optional<Account> fromOpt = accountDAO.findById(fromAccountId);
        if (fromOpt.isEmpty()) return false;
        Account from = fromOpt.get();
        if (from.getBalance().compareTo(amount) < 0) return false;

        // Resolve receiver FIRST — fail fast before touching any balances
        Account toAcc = null;
        if (toPayeeOrAccount.startsWith("@")) {
            java.util.Optional<User> toUserOpt = userDAO.findByPayeeAddress(toPayeeOrAccount);
            if (toUserOpt.isPresent()) {
                List<Account> toAccs = accountDAO.findByUserId(toUserOpt.get().getId());
                if (!toAccs.isEmpty()) toAcc = toAccs.get(0);
            }
        } else {
            try {
                java.util.Optional<Account> toAccOpt = accountDAO.findById(Integer.parseInt(toPayeeOrAccount));
                if (toAccOpt.isPresent()) toAcc = toAccOpt.get();
            } catch (NumberFormatException ignored) {}
        }

        if (toAcc == null) {
            return false; // Invalid recipient
        }
        
        // Prevent transfer to self
        if (toAcc.getId() == fromAccountId) {
            log.warn("Transfer to self blocked: accountId={}", fromAccountId);
            return false;
        }

        Connection conn = null;
        try {
            conn = DBManager.getConnection();
            conn.setAutoCommit(false);

            // Now safe to move money
            accountDAO.updateBalance(fromAccountId, from.getBalance().subtract(amount));
            txDAO.create(new Transaction(0, fromAccountId, "TRANSFER", amount, description, "Transfer", LocalDateTime.now().format(TS), toAcc.getId(), toPayeeOrAccount));

            accountDAO.updateBalance(toAcc.getId(), toAcc.getBalance().add(amount));
            txDAO.create(new Transaction(0, toAcc.getId(), "TRANSFER", amount, "Received from " + from.getAccountNumber(), "Transfer", LocalDateTime.now().format(TS), fromAccountId, null));

            conn.commit();
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            log.error("Transfer failed", e);
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public boolean billPay(int accountId, String biller, BigDecimal amount, String category) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        java.util.Optional<Account> accOpt = accountDAO.findById(accountId);
        if (accOpt.isEmpty() || accOpt.get().getBalance().compareTo(amount) < 0) return false;

        try (Connection conn = DBManager.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accOpt.get();
            accountDAO.updateBalance(conn, accountId, acc.getBalance().subtract(amount));
            txDAO.create(conn, new Transaction(0, accountId, "BILLPAY", amount, "Payment to " + biller, category, LocalDateTime.now().format(TS), 0, null));
            conn.commit();
            return true;
        } catch (Exception e) {
            log.warn("billPay failed for account {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    public boolean deposit(int accountId, BigDecimal amount, String desc) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        java.util.Optional<Account> accOpt = accountDAO.findById(accountId);
        if (accOpt.isEmpty()) return false;

        try (Connection conn = DBManager.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accOpt.get();
            accountDAO.updateBalance(conn, accountId, acc.getBalance().add(amount));
            txDAO.create(conn, new Transaction(0, accountId, "DEPOSIT", amount, desc, "Deposit", LocalDateTime.now().format(TS), 0, null));
            conn.commit();
            return true;
        } catch (Exception e) {
            log.warn("deposit failed for account {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    public boolean withdraw(int accountId, BigDecimal amount, String desc) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        java.util.Optional<Account> accOpt = accountDAO.findById(accountId);
        if (accOpt.isEmpty() || accOpt.get().getBalance().compareTo(amount) < 0) return false;

        try (Connection conn = DBManager.getConnection()) {
            conn.setAutoCommit(false);
            Account acc = accOpt.get();
            accountDAO.updateBalance(conn, accountId, acc.getBalance().subtract(amount));
            txDAO.create(conn, new Transaction(0, accountId, "WITHDRAW", amount, desc, "Cash", LocalDateTime.now().format(TS), 0, null));
            conn.commit();
            return true;
        } catch (Exception e) {
            log.warn("withdraw failed for account {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    public List<Transaction> getRecentTransactions(int accountId, int limit) {
        List<Transaction> all = txDAO.findByAccountId(accountId);
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    public Map<String, BigDecimal> getSpendingByCategory(int userId) {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        List<Account> accs = accountDAO.findByUserId(userId);
        for (Account a : accs) {
            for (Transaction t : txDAO.findByAccountId(a.getId())) {
                if (t.getAmount() != null && t.getAmount().compareTo(BigDecimal.ZERO) > 0 && 
                    ("WITHDRAW".equals(t.getTransactionType()) || "BILLPAY".equals(t.getTransactionType()))) {
                    String cat = t.getCategory() != null ? t.getCategory() : "Other";
                    map.merge(cat, t.getAmount(), BigDecimal::add);
                }
            }
        }
        return map;
    }

    public List<BigDecimal> getBalanceHistory(int userId, int months) {
        List<BigDecimal> history = new ArrayList<>();
        List<Account> accs = accountDAO.findByUserId(userId);
        BigDecimal total = accs.stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Simple implementation: repeat current total for each month
        // (Proper history would require storing balance snapshots over time)
        for (int i = 0; i < Math.max(1, months); i++) {
            history.add(total);
        }
        return history;
    }

    public BigDecimal getTotalBalance(int userId) {
        return accountDAO.findByUserId(userId).stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Account> getAccountsForUser(int userId) {
        return accountDAO.findByUserId(userId);
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public Account createAccount(int userId, String accountType) {
        if (!"CHECKING".equals(accountType) && !"SAVINGS".equals(accountType)) {
            return null;
        }
        String prefix = "CHECKING".equals(accountType) ? "CHK" : "SAV";
        // Much safer: prefix + userId + last 4 digits of current millis + small random
        long timePart = System.currentTimeMillis() % 10000;
        int randomPart = (int)(Math.random() * 100);
        String accNum = prefix + userId + String.format("%04d%02d", timePart, randomPart);
        Account acc = new Account(0, userId, accountType, accNum, BigDecimal.ZERO, LocalDateTime.now().format(TS));
        java.util.Optional<Account> createdOpt = accountDAO.create(acc);
        if (createdOpt.isEmpty()) {
            log.warn("Failed to create {} account for user {}", accountType, userId);
            return null;
        }
        return createdOpt.get();
    }

    public List<Account> getAllAccounts() {
        return accountDAO.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return txDAO.findAll();
    }

    public boolean applyLoan(int userId, BigDecimal amount, int term, BigDecimal rate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        Connection conn = null;
        try {
            conn = DBManager.getConnection();
            conn.setAutoCommit(false);
            Loan l = new Loan(0, userId, amount, term, rate, "PENDING", LocalDateTime.now().format(TS), null);
            loanDAO.create(l);
            conn.commit();
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            log.warn("applyLoan failed for user {}: {}", userId, e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public List<Loan> getLoansForUser(int userId) {
        return loanDAO.findByUserId(userId);
    }

    public List<Loan> getPendingLoans() {
        return loanDAO.findByStatus("PENDING");
    }

    public boolean approveLoan(int loanId, int creditAccountId) {
        java.util.Optional<Loan> lOpt = loanDAO.findById(loanId);
        if (lOpt.isEmpty()) return false;
        Loan l = lOpt.get();
        if (!"PENDING".equals(l.getStatus())) return false;

        // Security: ensure the credit account belongs to the loan applicant
        List<Account> userAccounts = accountDAO.findByUserId(l.getUserId());
        boolean ownsAccount = userAccounts.stream().anyMatch(a -> a.getId() == creditAccountId);
        if (!ownsAccount) {
            log.warn("approveLoan denied: account {} does not belong to user {}", creditAccountId, l.getUserId());
            return false;
        }

        Connection conn = null;
        try {
            conn = DBManager.getConnection();
            conn.setAutoCommit(false);
            loanDAO.updateStatus(loanId, "APPROVED", LocalDateTime.now().format(TS));
            java.util.Optional<Account> accOpt = accountDAO.findById(creditAccountId);
            if (accOpt.isPresent()) {
                Account acc = accOpt.get();
                accountDAO.updateBalance(conn, creditAccountId, acc.getBalance().add(l.getAmount()));
                txDAO.create(conn, new Transaction(0, creditAccountId, "LOAN", l.getAmount(), "Loan approved", "Loan", LocalDateTime.now().format(TS), 0, null));
            }
            conn.commit();
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            log.warn("approveLoan failed for loan {}: {}", loanId, e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public boolean denyLoan(int loanId) {
        java.util.Optional<Loan> lOpt = loanDAO.findById(loanId);
        if (lOpt.isEmpty()) return false;
        Loan l = lOpt.get();
        Connection conn = null;
        try {
            conn = DBManager.getConnection();
            conn.setAutoCommit(false);
            loanDAO.updateStatus(loanId, "DENIED", null);
            conn.commit();
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            log.warn("denyLoan failed for loan {}: {}", loanId, e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }
}
