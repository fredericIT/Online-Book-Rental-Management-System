package com.frederic.bookrenting.dao;

import com.frederic.bookrenting.model.User;
import com.frederic.bookrenting.util.DatabaseConnection;
import com.frederic.bookrenting.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String username, String password) throws SQLException {
        if (username == null || password == null)
            return null;
        username = username.trim();
        password = password.trim();

        System.out.println("DEBUG: Authenticating [" + username + "]");

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureAdminExists(conn);

            String sql = "SELECT * FROM users WHERE username = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String dbPass = rs.getString("password");
                        if (PasswordUtil.verifyPassword(password, dbPass)) {
                            int id = rs.getInt("id");
                            String role = rs.getString("role");
                            Integer customerId = (Integer) rs.getObject("customer_id");
                            System.out.println("DEBUG: Auth success for " + username + " with role " + role);
                            return new User(id, username, dbPass, role, customerId);
                        } else {
                            System.out.println("DEBUG: Auth failed for " + username + " - password mismatch");
                        }
                    } else {
                        System.out.println("DEBUG: Auth failed for " + username + " - user not found");
                    }
                }
            }
        }
        return null;
    }

    private void ensureAdminExists(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement stmt = conn.prepareStatement(countSql);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("DEBUG: DB Empty. Creating default admin.");
                String hashedPassword = PasswordUtil.hashPassword("admin123");
                String insertSql = "INSERT INTO users (username, password, role) VALUES ('admin', ?, 'ADMIN')";
                try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                    ins.setString(1, hashedPassword);
                    ins.executeUpdate();
                }
            }
        }
    }

    public boolean registerUser(User user) {
        if (user == null || user.getUsername() == null)
            return false;
        String username = user.getUsername().trim();
        String password = user.getPassword().trim();
        String role = user.getRole() != null ? user.getRole().toUpperCase() : "STAFF";

        System.out.println("DEBUG: Registering user [" + username + "] with role [" + role + "]");

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Duplicate check
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println("DEBUG: Registration failed - username [" + username + "] already exists.");
                        return false;
                    }
                }
            }

            String hashedPassword = PasswordUtil.hashPassword(password);
            String sql = "INSERT INTO users (username, password, role, customer_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, hashedPassword);
                stmt.setString(3, role);
                if (user.getCustomerId() != null) {
                    stmt.setInt(4, user.getCustomerId());
                } else {
                    stmt.setNull(4, java.sql.Types.INTEGER);
                }

                int rows = stmt.executeUpdate();
                System.out.println("DEBUG: Registration success for [" + username + "], rows affected: " + rows);
                return rows > 0;
            }
        } catch (SQLException e) {
            System.err.println("ERROR: Registration failed for [" + username + "]: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
