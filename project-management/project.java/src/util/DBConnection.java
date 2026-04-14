package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/university_timetable";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // set your MySQL password here if required

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
        } catch (SQLException e) {
            System.out.println("[ERROR] Database connection failed: " + e.getMessage());
            return null;
        }
    }
}
