package com.odap.util;

import com.odap.dao.*;
import com.odap.model.*;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.stream.Collectors;

public class DBManager {
    private static final Logger log = LoggerFactory.getLogger(DBManager.class);
    private static javax.sql.DataSource dataSource;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static Properties loadDbProperties() {
        Properties props = new Properties();
        try (InputStream is = DBManager.class.getResourceAsStream("/application.properties")) {
            if (is != null) props.load(is);
        } catch (Exception ignored) {}
        String url = System.getProperty("odap.db.url",
                System.getenv().getOrDefault("AETHERBANK_DB_URL", props.getProperty("db.url")));
        String user = System.getProperty("odap.db.user",
                System.getenv().getOrDefault("AETHERBANK_DB_USER", props.getProperty("db.user")));
        String pass = System.getProperty("odap.db.password",
                System.getenv().getOrDefault("AETHERBANK_DB_PASSWORD", props.getProperty("db.password")));
        if (url != null) props.setProperty("db.url", url);
        if (user != null) props.setProperty("db.user", user);
        if (pass != null) props.setProperty("db.password", pass);
        return props;
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (dataSource == null) {
            Properties dbProps = loadDbProperties();
            String url = dbProps.getProperty("db.url");
            String user = dbProps.getProperty("db.user");
            String pass = dbProps.getProperty("db.password");
            
            if (url == null || user == null || pass == null || pass.isEmpty()) {
                log.error("FATAL: Database credentials not configured. Set AETHERBANK_DB_URL, AETHERBANK_DB_USER, and AETHERBANK_DB_PASSWORD environment variables, or configure in application.properties");
                throw new RuntimeException("Database credentials not configured. See documentation for required environment variables.");
            }
            
            String finalUrl = url + (url.contains("?") ? "&" : "?") + "serverTimezone=UTC";
            try {
                com.zaxxer.hikari.HikariConfig cfg = new com.zaxxer.hikari.HikariConfig();
                cfg.setJdbcUrl(finalUrl);
                cfg.setUsername(user);
                cfg.setPassword(pass);
                cfg.setMaximumPoolSize(10);
                cfg.setMinimumIdle(1);
                cfg.setAutoCommit(true);
                cfg.setPoolName("OdapPool");
                com.zaxxer.hikari.HikariDataSource ds = new com.zaxxer.hikari.HikariDataSource(cfg);
                dataSource = ds;
                try (Connection c = ds.getConnection()) {
                    initializeDatabase(c);
                }
            } catch (Exception e) {
                log.error("FATAL: Failed to initialize HikariCP/DataSource. See logs for details.");
                throw new RuntimeException("MySQL connection failed. Ensure MySQL is running and credentials are configured.", e);
            }
        }
        return dataSource.getConnection();
    }

    private static void initializeDatabase(Connection connection) throws Exception {
        try (Statement st = connection.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // Data already seeded
                }
            } catch (SQLException ignored) {}
        }

        // If an older DB exists with `timestamp` column, migrate it to `created_at` automatically
        try (Statement ch = connection.createStatement()) {
            String checkCreated = "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME='transactions' AND COLUMN_NAME='created_at'";
            String checkTimestamp = "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME='transactions' AND COLUMN_NAME='timestamp'";
            try (ResultSet rs1 = ch.executeQuery(checkCreated)) {
                int hasCreated = (rs1.next() ? rs1.getInt(1) : 0);
                if (hasCreated == 0) {
                    try (ResultSet rs2 = ch.executeQuery(checkTimestamp)) {
                        int hasTimestamp = (rs2.next() ? rs2.getInt(1) : 0);
                        if (hasTimestamp > 0) {
                            log.info("[DB] Detected legacy 'timestamp' column in transactions; running migration to 'created_at'");
                            try {
                                ch.execute("ALTER TABLE transactions CHANGE `timestamp` `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP");
                                try { ch.execute("DROP INDEX IF EXISTS idx_transactions_timestamp"); } catch (SQLException ignored) {}
                                try { ch.execute("CREATE INDEX idx_transactions_created_at ON transactions(created_at)"); } catch (SQLException ignored) {}
                                log.info("[DB] Migration completed: 'timestamp' renamed to 'created_at'");
                            } catch (SQLException e) {
                                log.warn("[DB] Migration failed (non-fatal): {}", e.getMessage());
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            log.warn("[DB] Migration check failed: {}", e.getMessage());
        }

        InputStream is = DBManager.class.getResourceAsStream("/db/schema.sql");
        if (is == null) throw new RuntimeException("schema.sql not found");
        String schema = new BufferedReader(new InputStreamReader(is)).lines().collect(Collectors.joining("\n"));

        // Remove all SQL comments first (handles header comments reliably)
        String clean = schema
                .replaceAll("(?s)/\\*.*?\\*/", "")      // block comments
                .replaceAll("(?m)--.*?$", "");          // line comments

        // Execute schema statements one-by-one (required for MySQL JDBC)
        try (Statement st = connection.createStatement()) {
            String[] statements = clean.split(";");
            for (String raw : statements) {
                String sql = raw.trim();
                if (sql.isEmpty()) continue;
                log.info("[DB] Executing: {}", sql.replaceAll("\\s+", " ").substring(0, Math.min(80, sql.length())) + (sql.length() > 80 ? "..." : ""));
                try {
                    st.execute(sql);
                } catch (SQLException e) {
                    // Allow non-fatal failures (e.g. old MySQL not supporting CREATE INDEX IF NOT EXISTS)
                    log.warn("[DB] Warning: Statement failed (non-fatal): {}", e.getMessage());
                }
            }
        }
        seedDemoData();
    }

    private static void seedDemoData() {
        // DAOs used by seeding (they will obtain connections from the pool)
        UserDAO userDAO = new UserDAO();
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO txDAO = new TransactionDAO();
        LoanDAO loanDAO = new LoanDAO();
        Random rnd = new Random(42);

        log.info("[SEED] Starting demo data seeding...");

        String adminHash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        User admin = new User(0, "admin", adminHash, "System Admin", "admin@odap.com", "ADMIN", "@admin", LocalDateTime.now().format(TS));
        java.util.Optional<User> createdAdminOpt = userDAO.create(admin);
        if (createdAdminOpt.isEmpty() || createdAdminOpt.get().getId() == 0) {
            log.error("[SEED] ERROR: Failed to create admin user!");
            return;
        }
        User createdAdmin = createdAdminOpt.get();
        log.info("[SEED] Created admin user with id={}", createdAdmin.getId());

        BigDecimal initialBalance = new BigDecimal("1000.00");

        // Every account starts with ₹1000 (as requested) - use returned objects for correct IDs
        Account adminChk = new Account(0, createdAdmin.getId(), "CHECKING", "CHK999999", initialBalance, LocalDateTime.now().format(TS));
        Account adminSav = new Account(0, createdAdmin.getId(), "SAVINGS", "SAV999999", initialBalance, LocalDateTime.now().format(TS));
        java.util.Optional<Account> createdAdminChkOpt = accountDAO.create(adminChk);
        java.util.Optional<Account> createdAdminSavOpt = accountDAO.create(adminSav);
        if (createdAdminChkOpt.isPresent() && createdAdminSavOpt.isPresent()) {
            log.info("[SEED] Created admin accounts with ₹1000 balance each (ids: {}, {})", createdAdminChkOpt.get().getId(), createdAdminSavOpt.get().getId());
        }

        String[] customers = {"@jdoe", "@msmith", "@rchen"};
        String[] names = {"John Doe", "Maria Smith", "Ryan Chen"};

        BigDecimal[][] balances = {
            {initialBalance, initialBalance},
            {initialBalance, initialBalance},
            {initialBalance, initialBalance}
        };

        for (int i = 0; i < 3; i++) {
            String hash = BCrypt.hashpw("pass123", BCrypt.gensalt());
            User u = new User(0, customers[i], hash, names[i], names[i].toLowerCase().replace(" ", ".") + "@mail.com", "CUSTOMER", customers[i], LocalDateTime.now().minusDays(200 + i).format(TS));
            java.util.Optional<User> createdUserOpt = userDAO.create(u);
            if (createdUserOpt.isEmpty() || createdUserOpt.get().getId() == 0) {
                log.error("[SEED] ERROR: Failed to create customer {}", customers[i]);
                continue;
            }
            User createdUser = createdUserOpt.get();
            int uid = createdUser.getId();
            log.info("[SEED] Created customer {} with id={}", customers[i], uid);

            Account chk = new Account(0, uid, "CHECKING", "CHK" + (100000 + i), balances[i][0], LocalDateTime.now().minusDays(180).format(TS));
            Account sav = new Account(0, uid, "SAVINGS", "SAV" + (200000 + i), balances[i][1], LocalDateTime.now().minusDays(180).format(TS));
            java.util.Optional<Account> createdChkOpt = accountDAO.create(chk);
            java.util.Optional<Account> createdSavOpt = accountDAO.create(sav);
            if (createdChkOpt.isEmpty() || createdSavOpt.isEmpty()) {
                log.error("[SEED] ERROR: Failed to create accounts for {}", customers[i]);
                continue;
            }

            int cid = createdChkOpt.get().getId();
            int sid = createdSavOpt.get().getId();

            // Seed 12-15 varied tx per customer over 8 months
            LocalDateTime base = LocalDateTime.now().minusMonths(8);
            BigDecimal balChk = balances[i][0];
            BigDecimal balSav = balances[i][1];

            for (int t = 0; t < 14; t++) {
                LocalDateTime ts = base.plusDays(t * 17 + rnd.nextInt(5));
                String tstamp = ts.format(TS);
                int type = rnd.nextInt(6);
                try {
                    if (type == 0) {
                        // Use integer cents to avoid floating point issues
                        int cents = 10000 + rnd.nextInt(30000);
                        BigDecimal amt = new BigDecimal(cents).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                        balChk = balChk.add(amt);
                        txDAO.create(new Transaction(0, cid, "DEPOSIT", amt, "Salary deposit", "Salary", tstamp, null, null));
                    } else if (type == 1) {
                        int cents = 5000 + rnd.nextInt(25000);
                        BigDecimal amt = new BigDecimal(cents).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                        if (balChk.compareTo(amt) >= 0) {
                            balChk = balChk.subtract(amt);
                            String[] cats = {"Groceries", "Transport", "Dining", "Utilities"};
                            txDAO.create(new Transaction(0, cid, "WITHDRAW", amt, "Debit card purchase", cats[rnd.nextInt(4)], tstamp, null, null));
                        }
                    } else if (type == 2) {
                        int cents = 10000 + rnd.nextInt(30000);
                        BigDecimal amt = new BigDecimal(cents).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                        if (balChk.compareTo(amt) >= 0) {
                            balChk = balChk.subtract(amt);
                            txDAO.create(new Transaction(0, cid, "TRANSFER", amt, "Internal transfer to savings", "Transfer", tstamp, sid, null));
                            balSav = balSav.add(amt);
                        }
                    } else if (type == 3) {
                        int cents = 5000 + rnd.nextInt(15000);
                        BigDecimal amt = new BigDecimal(cents).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                        if (balChk.compareTo(amt) >= 0) {
                            balChk = balChk.subtract(amt);
                            txDAO.create(new Transaction(0, cid, "BILLPAY", amt, "Bill payment", "Utilities", tstamp, null, null));
                        }
                    } else if (type == 4 && i == 0) {
                        BigDecimal amt = new BigDecimal("500.00");
                        balChk = balChk.add(amt);
                        txDAO.create(new Transaction(0, cid, "LOAN", amt, "Loan disbursement", "Loan", tstamp, null, null));
                    } else {
                        int cents = 2000 + rnd.nextInt(6000);
                        BigDecimal amt = new BigDecimal(cents).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                        if (balChk.compareTo(amt) >= 0) {
                            balChk = balChk.subtract(amt);
                            txDAO.create(new Transaction(0, cid, "BILLPAY", amt, "Subscription", "Entertainment", tstamp, null, null));
                        }
                    }
                } catch (Exception e) {
                    log.warn("[SEED] Skipping transaction creation due to error: {}", e.getMessage());
                }
            }
            accountDAO.updateBalance(cid, balChk);
            accountDAO.updateBalance(sid, balSav);

            if (i == 0) {
                Loan ln = new Loan(0, uid, new BigDecimal("500.00"), 12, new BigDecimal("10.5"), "APPROVED", LocalDateTime.now().minusMonths(3).format(TS), LocalDateTime.now().minusMonths(3).format(TS));
                loanDAO.create(ln);
            }
        }
        log.info("[SEED] Demo data seeding completed successfully.");
    }

    public static void shutdown() {
        if (dataSource instanceof com.zaxxer.hikari.HikariDataSource) {
            try { ((com.zaxxer.hikari.HikariDataSource) dataSource).close(); } catch (Exception ignored) {}
            dataSource = null;
        }
    }

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(DBManager::shutdown));
    }
}
