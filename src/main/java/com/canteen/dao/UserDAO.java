package com.canteen.dao;

import com.canteen.model.User;
import com.canteen.model.User.UserRole;
import com.canteen.util.DatabaseConnector;

import java.sql.*;
import java.time.LocalDate;

public class UserDAO {
    /**
     * Validates user credentials against the database.
     * @return A User object if valid, otherwise null.
     */
    public User validateUser(String username, String password) {
        // In a real app, passwords should be hashed. This is a simple check for the project.
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("user_id");
                    Date dob = rs.getDate("date_of_birth");
                    LocalDate dateOfBirth = (dob != null) ? dob.toLocalDate() : null;
                    UserRole role = UserRole.valueOf(rs.getString("role").toUpperCase());
                    return new User(id, username, dateOfBirth, role);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Log the error
        }
        return null; // User not found or error occurred
    }
}