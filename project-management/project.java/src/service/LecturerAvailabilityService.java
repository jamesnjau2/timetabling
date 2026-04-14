package service;

import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LecturerAvailabilityService {

    public boolean setAvailability(int lecturerId, String day, String startTime, String endTime) {
        String deleteSql = "DELETE FROM lecturer_availability WHERE lecturer_id = ? AND day_of_week = ? " +
                           "AND start_time = ? AND end_time = ?";
        String insertSql = "INSERT INTO lecturer_availability (lecturer_id, day_of_week, start_time, end_time) " +
                           "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setInt(1, lecturerId);
                del.setString(2, day);
                del.setString(3, startTime);
                del.setString(4, endTime);
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                ins.setInt(1, lecturerId);
                ins.setString(2, day);
                ins.setString(3, startTime);
                ins.setString(4, endTime);
                ins.executeUpdate();
            }
            System.out.println("[SUCCESS] Availability set for " + day + " " + startTime + "-" + endTime);
            return true;
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to set availability: " + e.getMessage());
            return false;
        }
    }

    public List<String> getAvailability(int lecturerId) {
        List<String> slots = new ArrayList<>();
        String sql = "SELECT day_of_week, start_time, end_time FROM lecturer_availability " +
                     "WHERE lecturer_id = ? ORDER BY FIELD(day_of_week,'Monday','Tuesday','Wednesday','Thursday','Friday'), start_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                slots.add(rs.getString("day_of_week") + "  " +
                          rs.getString("start_time") + " - " + rs.getString("end_time"));
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch availability: " + e.getMessage());
        }
        return slots;
    }
}
