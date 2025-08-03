package com.canteen.model;
import java.time.LocalDate;
public class User {
    private int userId;
    private String username;
    private LocalDate dateOfBirth; // For birthday discounts
    private UserRole role;

    public enum UserRole {
        CUSTOMER, ADMIN
    }

    // Constructor
    public User(int userId, String username, LocalDate dateOfBirth, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.dateOfBirth = dateOfBirth;
        this.role = role;
    }

    // Getters
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public UserRole getRole() { return role; }
}