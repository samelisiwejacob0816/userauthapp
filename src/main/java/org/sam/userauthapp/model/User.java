package org.sam.userauthapp.model;


import java.time.LocalDateTime;

/**
 * User model class representing a user in the system.
 * This class maps to the 'users' table in the database.
 */
public class User {
    private int id;
    private String username;
    private String password; // This will store the hashed password
    private String email;
    private String fullName;
    private String role; // "USER" or "ADMIN"
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // No-argument constructor required for JavaBean pattern
    public User() {}

    /**
     * Constructor for creating new users.
     * @param username Unique username
     * @param email Unique email
     * @param password Hashed password
     * @param fullName User's full name
     */
    public User(String username, String email, String password, String fullName) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = "USER"; // Default role
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Check if user has admin privileges.
     * Used for role-based access control.
     */
    public boolean isAdmin() {
        return "ADMIN".equals(this.role);
    }
}