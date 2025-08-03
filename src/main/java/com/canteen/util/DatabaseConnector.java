package com.canteen.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class DatabaseConnector {
    // Make sure your database name is correct
    private static final String URL = "jdbc:mysql://localhost:3306/canteen_db";
    // Replace with your MySQL username and password
    private static final String USER = "root";
    private static final String PASSWORD = "tnlogesh";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
