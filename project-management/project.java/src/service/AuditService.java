package service;

import util.DBConnection;

import java.sql.*;

public class AuditService {

    /**
     * Logs an action to the audit_log table.
     *
     * @param userId  0 if the action is unauthenticated (e.g. failed login)
     * @param action  short action label e.g. "LOGIN_SUCCESS", "ADD_COURSE"
     * @param details additional context about the action
     */
    public static void log(int userId, String action, String details) {
        String sql = "INSERT INTO audit_log (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (userId > 0) stmt.setInt(1, userId);
            else stmt.setNull(1, Types.INTEGER);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        } catch (Exception e) {
            System.out.println("[WARNING] Audit log failed: " + e.getMessage());
        }
    }

    /**
     * Prints the most recent audit log entries to the console.
     *
     * @param limit number of entries to display
     */
    public static void printRecentLogs(int limit) {
        String sql = "SELECT al.id, u.username, al.action, al.details, al.timestamp " +
                     "FROM audit_log al LEFT JOIN users u ON al.user_id = u.id " +
                     "ORDER BY al.timestamp DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            System.out.println("\n--- AUDIT LOG (last " + limit + " entries) ---");
            System.out.printf("%-5s %-15s %-20s %-35s %s%n", "ID", "User", "Action", "Details", "Timestamp");
            System.out.println("-".repeat(95));
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-5d %-15s %-20s %-35s %s%n",
                    rs.getInt("id"),
                    rs.getString("username") != null ? rs.getString("username") : "N/A",
                    rs.getString("action"),
                    rs.getString("details") != null ? rs.getString("details") : "",
                    rs.getTimestamp("timestamp")
                );
            }
            if (!any) System.out.println("No log entries found.");
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch audit log: " + e.getMessage());
        }
    }
}
