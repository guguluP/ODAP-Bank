package com.odap.dao;

import com.odap.model.Transaction;
import com.odap.util.DBManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionDAO {
    private static final Logger log = LoggerFactory.getLogger(TransactionDAO.class);
    private static final boolean HAS_CREATED_AT;

    static {
        boolean has = false;
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'transactions' AND COLUMN_NAME = 'created_at'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) has = true;
        } catch (Exception e) {
            // If we cannot determine, assume false and let queries fall back
            log.warn("[TransactionDAO] Could not determine presence of created_at column: {}", e.getMessage());
        }
        HAS_CREATED_AT = has;
    }

    public List<Transaction> findByAccountId(int accountId) {
        List<Transaction> list = new ArrayList<>();
        String sql = HAS_CREATED_AT ? "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC" : "SELECT * FROM transactions WHERE account_id = ? ORDER BY `timestamp` DESC";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            log.error("[TransactionDAO] SQL error in findByAccountId accountId={}", accountId, e);
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = HAS_CREATED_AT ? "SELECT * FROM transactions ORDER BY created_at DESC" : "SELECT * FROM transactions ORDER BY `timestamp` DESC";
        try (Connection c = DBManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.error("[TransactionDAO] SQL error in findAll", e);
            throw new RuntimeException(e);
        }
        return list;
    }

    public Optional<Transaction> create(Connection conn, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, description, category, created_at, to_account_id, payee_address) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getAccountId());
            ps.setString(2, t.getTransactionType());
            ps.setBigDecimal(3, t.getAmount());
            ps.setString(4, t.getDescription());
            ps.setString(5, t.getCategory());
            ps.setString(6, t.getTimestamp());
            if (t.getToAccountId() != null) ps.setInt(7, t.getToAccountId()); else ps.setNull(7, Types.INTEGER);
            if (t.getPayeeAddress() != null) ps.setString(8, t.getPayeeAddress()); else ps.setNull(8, Types.VARCHAR);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) t.setId(keys.getInt(1));
            }
            return Optional.of(t);
        }
    }

    public Optional<Transaction> create(Transaction t) {
        try (Connection c = DBManager.getConnection()) {
            return create(c, t);
        } catch (SQLException e) {
            log.error("[TransactionDAO] SQL error in create: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private Transaction map(ResultSet rs) throws SQLException {
        Integer toAcc = rs.getObject("to_account_id") != null ? rs.getInt("to_account_id") : null;
        String timeCol = HAS_CREATED_AT ? "created_at" : (hasColumn(rs, "created_at") ? "created_at" : "timestamp");
        String ts = null;
        try { ts = rs.getString(timeCol); } catch (SQLException ignored) { ts = rs.getString("timestamp"); }
        return new Transaction(
            rs.getInt("id"),
            rs.getInt("account_id"),
            rs.getString("transaction_type"),
            rs.getBigDecimal("amount"),
            rs.getString("description"),
            rs.getString("category"),
            ts,
            toAcc,
            rs.getString("payee_address")
        );
    }

    private boolean hasColumn(ResultSet rs, String columnName) {
        try {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            for (int i = 1; i <= cols; i++) {
                if (columnName.equalsIgnoreCase(md.getColumnLabel(i)) || columnName.equalsIgnoreCase(md.getColumnName(i))) return true;
            }
        } catch (SQLException ignored) {}
        return false;
    }
}