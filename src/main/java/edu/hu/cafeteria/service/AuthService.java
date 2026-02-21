package edu.hu.cafeteria.service;

import edu.hu.cafeteria.util.DBConnection;
import java.sql.*;

public class AuthService {

    /**
     * Authenticates user login
     * @param username Username
     * @param password Password
     * @param userType User type (STUDENT, ADMIN, SYSTEM_ADMIN)
     * @return User ID if successful, -1 if failed
     */
    public int authenticate(String username, String password, String userType) {
        String sql = "SELECT user_id FROM users WHERE username = ? AND password = ? AND user_type = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, userType);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Gets student ID for a user
     */
    public int getStudentId(int userId) {
        String sql = "SELECT student_id FROM students WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("student_id");
            }

        } catch (SQLException e) {
            System.err.println("Error getting student ID: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Checks if student profile exists
     */
    public boolean isStudentProfileComplete(int userId) {
        String sql = "SELECT COUNT(*) FROM students WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println("Error checking student profile: " + e.getMessage());
            return false;
        }
    }
}