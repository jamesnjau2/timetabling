package service;

import model.Timetable;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimetableService {

    public boolean addEntry(int moduleId, int roomId, int lecturerId,
                            String day, String startTime, String endTime) {
        String sql = "INSERT INTO timetable (module_id, room_id, lecturer_id, day_of_week, start_time, end_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, moduleId);
            stmt.setInt(2, roomId);
            stmt.setInt(3, lecturerId);
            stmt.setString(4, day);
            stmt.setString(5, startTime);
            stmt.setString(6, endTime);
            stmt.executeUpdate();
            System.out.println("[SUCCESS] Timetable entry added.");
            return true;
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to add timetable entry: " + e.getMessage());
            return false;
        }
    }

    public List<Timetable> getAllEntries() {
        List<Timetable> list = new ArrayList<>();
        String sql = "SELECT * FROM timetable";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Timetable(
                    rs.getInt("id"), rs.getInt("module_id"), rs.getInt("room_id"),
                    rs.getInt("lecturer_id"), rs.getString("day_of_week"),
                    rs.getString("start_time"), rs.getString("end_time")
                ));
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch timetable: " + e.getMessage());
        }
        return list;
    }

    public List<Timetable> getByLecturer(int lecturerId) {
        List<Timetable> list = new ArrayList<>();
        String sql = "SELECT * FROM timetable WHERE lecturer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Timetable(
                    rs.getInt("id"), rs.getInt("module_id"), rs.getInt("room_id"),
                    rs.getInt("lecturer_id"), rs.getString("day_of_week"),
                    rs.getString("start_time"), rs.getString("end_time")
                ));
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch timetable: " + e.getMessage());
        }
        return list;
    }

    public boolean deleteEntry(int id) {
        String sql = "DELETE FROM timetable WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Entry deleted.");
                return true;
            } else {
                System.out.println("[WARNING] Entry not found.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to delete entry: " + e.getMessage());
            return false;
        }
    }
}
