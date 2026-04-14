package service;

import model.Course;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseService {

    public boolean addCourse(String courseName, String courseCode) {
        String sql = "INSERT INTO courses (course_name, course_code) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseName);
            stmt.setString(2, courseCode);
            stmt.executeUpdate();
            System.out.println("[SUCCESS] Course added: " + courseName);
            return true;
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to add course: " + e.getMessage());
            return false;
        }
    }

    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("course_name"),
                    rs.getString("course_code")
                ));
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to fetch courses: " + e.getMessage());
        }
        return courses;
    }

    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Course deleted.");
                return true;
            } else {
                System.out.println("[WARNING] Course not found.");
                return false;
            }
        } catch (Exception e) {
            System.out.println("[ERROR] Failed to delete course: " + e.getMessage());
            return false;
        }
    }
}
