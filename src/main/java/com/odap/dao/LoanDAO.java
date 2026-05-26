package com.odap.dao;

import com.odap.model.Loan;
import com.odap.util.DBManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {
    private static final Logger log = LoggerFactory.getLogger(LoanDAO.class);

    public java.util.Optional<Loan> findById(int id) {
        String sql = "SELECT * FROM loans WHERE id = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
            }
        } catch (SQLException e) { log.error("[LoanDAO] SQL error in findById id={}", id, e); throw new RuntimeException(e); }
        return java.util.Optional.empty();
    }

    public List<Loan> findByUserId(int userId) {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("[LoanDAO] SQL error in findByUserId userId={}", userId, e); throw new RuntimeException(e); }
        return list;
    }

    public List<Loan> findByStatus(String status) {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT * FROM loans WHERE status = ? ORDER BY created_at";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("[LoanDAO] SQL error in findByStatus status={}", status, e); throw new RuntimeException(e); }
        return list;
    }

    public List<Loan> findAll() {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT * FROM loans ORDER BY created_at DESC";
        try (Connection c = DBManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { log.error("[LoanDAO] SQL error in findAll", e); throw new RuntimeException(e); }
        return list;
    }

    public java.util.Optional<Loan> create(java.sql.Connection conn, Loan l) throws SQLException {
        String sql = "INSERT INTO loans (user_id, amount, term_months, interest_rate, status) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getUserId());
            ps.setBigDecimal(2, l.getAmount());
            ps.setInt(3, l.getTermMonths());
            ps.setBigDecimal(4, l.getInterestRate());
            ps.setString(5, l.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) l.setId(keys.getInt(1));
            }
            return java.util.Optional.of(l);
        }
    }

    // convenience wrapper
    public java.util.Optional<Loan> create(Loan l) {
        try (Connection c = DBManager.getConnection()) {
            return create(c, l);
        } catch (SQLException e) {
            log.error("[LoanDAO] SQL error in create: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    public void updateStatus(int id, String status, String approvedAt) {
        String sql = "UPDATE loans SET status = ?, approved_at = ? WHERE id = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            if (approvedAt != null) ps.setString(2, approvedAt); else ps.setNull(2, Types.VARCHAR);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) { log.error("[LoanDAO] SQL error in updateStatus id={}", id, e); throw new RuntimeException(e); }
    }

    private Loan map(ResultSet rs) throws SQLException {
        return new Loan(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getBigDecimal("amount"),
            rs.getInt("term_months"),
            rs.getBigDecimal("interest_rate"),
            rs.getString("status"),
            rs.getString("created_at"),
            rs.getString("approved_at")
        );
    }
}
