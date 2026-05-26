package com.odap.service;

import com.odap.dao.AccountDAO;
import com.odap.dao.UserDAO;
import com.odap.model.Account;
import com.odap.model.User;
import com.odap.util.DBManager;
import com.odap.util.ErrorHandler;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserDAO userDAO = new UserDAO();
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public User login(String username, String password) {
        if (ErrorHandler.isLoginLocked(username)) {
            log.warn("Login blocked due to lockout: {}", username);
            return null;
        }
        
        java.util.Optional<User> uOpt = userDAO.findByUsername(username);
        if (uOpt.isPresent() && BCrypt.checkpw(password, uOpt.get().getPasswordHash())) {
            ErrorHandler.resetFailedLogins(username);
            return uOpt.get();
        }
        
        ErrorHandler.recordFailedLogin(username);
        return null;
    }

    public User register(String fullName, String email, String password) {
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        String ts = LocalDateTime.now().format(TS);

        Connection conn = null;
        try {
            conn = DBManager.getConnection();
            conn.setAutoCommit(false);

            String base = fullName.toLowerCase().replaceAll("[^a-z]", "");
            String payee = "@" + base;
            int suffix = 1;
            while (true) {
                try {
                    java.util.Optional<User> existing = userDAO.findByPayeeAddress(payee);
                    if (existing.isEmpty()) existing = userDAO.findByUsername(payee);
                    if (existing.isEmpty()) break;
                    payee = "@" + base + suffix++;
                } catch (RuntimeException e) {
                    if (e.getMessage() != null && e.getMessage().contains("SQL")) {
                        throw e;
                    }
                    break;
                }
            }
            User u = new User(0, payee, hash, fullName, email, "CUSTOMER", payee, ts);

            java.util.Optional<User> createdOpt = userDAO.create(u);
            if (createdOpt.isEmpty() || createdOpt.get().getId() <= 0) {
                conn.rollback();
                log.error("User registration failed for name='{}'", fullName);
                return null;
            }
            User created = createdOpt.get();

            // Create default accounts atomically
            AccountDAO accountDAO = new AccountDAO();
            BigDecimal initial = new BigDecimal("1000.00");

            Account chk = new Account(0, created.getId(), "CHECKING", "CHK" + (100000 + created.getId()), initial, ts);
            Account sav = new Account(0, created.getId(), "SAVINGS", "SAV" + (200000 + created.getId()), initial, ts);

            java.util.Optional<Account> createdChkOpt = accountDAO.create(chk);
            java.util.Optional<Account> createdSavOpt = accountDAO.create(sav);

            if (createdChkOpt.isEmpty() || createdSavOpt.isEmpty()) {
                conn.rollback();
                log.error("Failed to create default accounts for new user id={}", created.getId());
                return null;
            }

            conn.commit();
            return created;

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            log.error("Registration transaction failed for name='{}'", fullName, e);
            return null;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    public boolean changePassword(int userId, String oldPass, String newPass) {
        java.util.Optional<User> uOpt = userDAO.findById(userId);
        if (uOpt.isEmpty() || !BCrypt.checkpw(oldPass, uOpt.get().getPasswordHash())) return false;
        User u = uOpt.get();
        u.setPasswordHash(BCrypt.hashpw(newPass, BCrypt.gensalt()));
        userDAO.update(u);
        return true;
    }

    public User getUserByPayee(String payee) {
        return userDAO.findByPayeeAddress(payee).orElse(null);
    }

    public boolean updateProfile(User u) {
        if (u == null || u.getId() <= 0) return false;
        // Basic validation
        if (u.getFullName() == null || u.getFullName().trim().isEmpty()) return false;
        userDAO.update(u);
        return true;
    }
}
