package service;

import model.Room;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomService {

    public boolean addRoom(String roomName, int capacity) {
        String sql = "INSERT INTO rooms (room_name, capacity) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roomName);
            stmt.setInt(2, capacity);
            stmt.executeUpdate();
            System.out.println("[SUCCESS] Room added: " + roomName);
            return true;
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to add room: " + e.getMessage());
            return false;
        }
    }

    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rooms.add(new Room(
                    rs.getInt("id"),
                    rs.getString("room_name"),
                    rs.getInt("capacity")
                ));
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch rooms: " + e.getMessage());
        }
        return rooms;
    }

    public boolean deleteRoom(int id) {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Room deleted.");
                return true;
            } else {
                System.out.println("[WARNING] Room not found.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to delete room: " + e.getMessage());
            return false;
        }
    }
}
