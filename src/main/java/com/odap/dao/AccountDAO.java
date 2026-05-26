package com.odap.dao;

import com.odap.model.Account;
import com.odap.util.DBManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    private static final Logger log = LoggerFactory.getLogger(AccountDAO.class);

    public java.util.Optional<Account> findById(int id) {
        String sql = "SELECT * FROM accounts WHERE id = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
            }
        } catch (SQLException e) { log.error("[AccountDAO] SQL error in findById id={}", id, e); throw new RuntimeException(e); }
        return java.util.Optional.empty();
    }

    public List<Account> findByUserId(int userId) {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE user_id = ? ORDER BY account_type";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("[AccountDAO] SQL error in findByUserId userId={}", userId, e); throw new RuntimeException(e); }
        return list;
    }

    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY created_at";
        try (Connection c = DBManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { log.error("[AccountDAO] SQL error in findAll", e); throw new RuntimeException(e); }
        return list;
    }

    public java.util.Optional<Account> create(Account a) {
        try (Connection c = DBManager.getConnection()) {
            return create(c, a);
        } catch (SQLException e) {
            log.error("[AccountDAO] Failed to create account {}: {}", a.getAccountNumber(), e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    public java.util.Optional<Account> create(java.sql.Connection conn, Account a) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_type, account_number, balance, created_at) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getUserId());
            ps.setString(2, a.getAccountType());
            ps.setString(3, a.getAccountNumber());
            ps.setBigDecimal(4, a.getBalance());
            ps.setString(5, a.getCreatedAt());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getInt(1));
            }
            return java.util.Optional.of(a);
        }
    }

    public void updateBalance(java.sql.Connection conn, int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance != null ? newBalance : BigDecimal.ZERO);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    // Backwards-compatible convenience method that obtains its own connection
    public void updateBalance(int accountId, BigDecimal newBalance) {
        try (Connection c = DBManager.getConnection()) {
            updateBalance(c, accountId, newBalance);
        } catch (SQLException e) {
            log.error("[AccountDAO] SQL error in updateBalance accountId={}", accountId, e);
            throw new RuntimeException(e);
        }
    }

    private Account map(ResultSet rs) throws SQLException {
        return new Account(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("account_type"),
            rs.getString("account_number"),
            rs.getBigDecimal("balance"),
            rs.getString("created_at")
        );
    }
}
