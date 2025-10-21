package org.sam.userauthapp.dao;

import org.sam.userauthapp.model.User;
import org.sam.userauthapp.util.DatabaseConnection;
import org.sam.userauthapp.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Data Access Object for User entities.
 */
public class UserDAO {
    private static final Logger logger = Logger.getLogger(UserDAO.class.getName());

    // SQL queries
    private static final String INSERT_USER =
            "INSERT INTO users (username, password, email, full_name, role) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_USER_BY_ID =
            "SELECT * FROM users WHERE id = ?";
    private static final String SELECT_USER_BY_USERNAME =
            "SELECT * FROM users WHERE username = ?";
    private static final String SELECT_USER_BY_EMAIL =
            "SELECT * FROM users WHERE email = ?";
    private static final String SELECT_ALL_USERS =
            "SELECT * FROM users ORDER BY created_at DESC";
    private static final String UPDATE_USER =
            "UPDATE users SET email = ?, full_name = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    private static final String UPDATE_USER_PASSWORD =
            "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    private static final String DELETE_USER =
            "DELETE FROM users WHERE id = ?";

    /**
     * Creates a new user in the database.
     * Passwords should be hashed before calling this method.
     */
    public Optional<User> createUser(User user) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword()); // Already hashed
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getFullName());
            statement.setString(5, user.getRole());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                    return Optional.of(user);
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.severe("Error creating user: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Authenticates a user by username and password.
     */
    public Optional<User> authenticateUser(String username, String plainPassword) {
        Optional<User> userOptional = getUserByUsername(username);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (PasswordUtil.verifyPassword(plainPassword, user.getPassword())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves user by username.
     */
    public Optional<User> getUserByUsername(String username) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_USERNAME)) {

            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.severe("Error getting user by username: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Retrieves user by ID.
     */
    public Optional<User> getUserById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_ID)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.severe("Error getting user by ID: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Updates user profile information (excluding password).
     */
    public boolean updateUser(User user) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_USER)) {

            statement.setString(1, user.getEmail());
            statement.setString(2, user.getFullName());
            statement.setInt(3, user.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("Error updating user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates user password.
     */
    public boolean updateUserPassword(int userId, String hashedPassword) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_USER_PASSWORD)) {

            statement.setString(1, hashedPassword);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("Error updating user password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all users from the database.
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_USERS);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }
        } catch (SQLException e) {
            logger.severe("Error getting all users: " + e.getMessage());
        }
        return users;
    }

    /**
     * Retrieves user by email address.
     * Used for duplicate checking during registration.
     */
    public Optional<User> getUserByEmail(String email) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_EMAIL)) {

            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
            }
        } catch (SQLException e) {
            logger.severe("Error getting user by email: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Maps a ResultSet row to a User object.
     */
    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password")); // hashed password
        user.setEmail(resultSet.getString("email"));
        user.setFullName(resultSet.getString("full_name")); // matches your column name
        user.setRole(resultSet.getString("role"));
        user.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
        return user;
    }
}