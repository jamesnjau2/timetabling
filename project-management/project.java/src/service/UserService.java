package service;

import model.User;
import util.DBConnection;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserService {

    /**
     * Registers a new user. Password is BCrypt-hashed before storing.
     */
    public boolean register(String username, String password, String role) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, PasswordUtil.hashPassword(password));
            stmt.setString(3, role);
            stmt.executeUpdate();

            AuditService.log(0, "REGISTER", "New user registered: " + username + " [" + role + "]");
            System.out.println("[SUCCESS] User registered: " + username);
            return true;

        } catch (Exception e) {
            System.out.println("[ERROR] Registration failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Fetches a user by username using a prepared statement.
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("role")
                );
            }

        } catch (Exception e) {
            System.out.println("[ERROR] Error fetching user: " + e.getMessage());
        }
        return null;
    }
}
