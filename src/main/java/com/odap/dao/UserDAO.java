package com.odap.dao;

import com.odap.model.User;
import com.odap.util.DBManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final Logger log = LoggerFactory.getLogger(UserDAO.class);

    public java.util.Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
            }
        } catch (SQLException e) { log.error("[UserDAO] SQL error in findById id={}", id, e); throw new RuntimeException(e); }
        return java.util.Optional.empty();
    }

    public java.util.Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
            }
        } catch (SQLException e) { log.error("[UserDAO] SQL error in findByUsername username={}", username, e); throw new RuntimeException(e); }
        return java.util.Optional.empty();
    }

    public java.util.Optional<User> findByPayeeAddress(String payee) {
        String sql = "SELECT * FROM users WHERE payee_address = ?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, payee);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return java.util.Optional.of(map(rs));
            }
        } catch (SQLException e) { log.error("[UserDAO] SQL error in findByPayeeAddress payee={}", payee, e); throw new RuntimeException(e); }
        return java.util.Optional.empty();
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection c = DBManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { log.error("[UserDAO] SQL error in findAll", e); throw new RuntimeException(e); }
        return list;
    }

    public java.util.Optional<User> create(User u) {
        // convenience method that obtains its own connection
        try (Connection c = DBManager.getConnection()) {
            return create(c, u);
        } catch (SQLException e) {
            log.error("[UserDAO] Failed to create user '{}': {}", u.getUsername(), e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    public java.util.Optional<User> create(java.sql.Connection conn, User u) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, role, payee_address, created_at) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getRole());
            ps.setString(6, u.getPayeeAddress());
            ps.setString(7, u.getCreatedAt());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setId(keys.getInt(1));
            }
            return java.util.Optional.of(u);
        }
    }

    public void update(User u) {
        String sql = "UPDATE users SET full_name=?, email=?, password_hash=? WHERE id=?";
        try (Connection c = DBManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) { log.error("[UserDAO] SQL error in update id={}", u.getId(), e); throw new RuntimeException(e); }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("role"),
            rs.getString("payee_address"),
            rs.getString("created_at")
        );
    }
}
