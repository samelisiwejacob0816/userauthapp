package org.sam.userauthapp.service;

import org.sam.userauthapp.dao.UserDAO;
import org.sam.userauthapp.model.User;
import org.sam.userauthapp.util.PasswordUtil;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Service layer for user-related business logic.
 * Separates business rules from data access logic.
 * Provides a clean API for controllers to use.
 */
public class UserService {
    private final UserDAO userDAO;
    private static final Logger logger = Logger.getLogger(UserService.class.getName());
    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Registers a new user with validation and password hashing.
     *
     * @param username Unique username
     * @param email Unique email
     * @param password Plain text password (will be hashed)
     * @param fullName User's full name
     * @return Optional containing registered user if successful
     */
    public Optional<User> registerUser(String username, String email, String password, String fullName) {
        // Input validation
        if (!isValidUsername(username) || !isValidEmail(email) || !isValidPassword(password)) {
            logger.warning("User registration failed: Invalid input data");
            return Optional.empty();
        }

        // Check if username or email already exists
        if (userDAO.getUserByUsername(username).isPresent()) {
            logger.warning("Registration failed: Username already exists - " + username);
            return Optional.empty();
        }

        if (userDAO.getUserByEmail(email).isPresent()) {
            logger.warning("Registration failed: Email already exists - " + email);
            return Optional.empty();
        }

        // Hash password before storing
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Create and save user
        User user = new User(username, email, hashedPassword, fullName);
        return userDAO.createUser(user);
    }

    /**
     * Authenticates a user with username and password.
     *
     * @param username The username
     * @param password Plain text password
     * @return Optional containing user if authentication successful
     */
    public Optional<User> loginUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        return userDAO.authenticateUser(username, password);
    }

    /**
     * Updates user profile information.
     *
     * @param user User object with updated information
     * @return true if update successful
     */
    public boolean updateUserProfile(User user) {
        // Additional validation can be added here
        return userDAO.updateUser(user);
    }

    /**
     * Updates user password.
     *
     * @param userId User ID
     * @param newPassword New plain text password (will be hashed)
     * @return true if update successful
     */
    public boolean updateUserPassword(int userId, String newPassword) {
        if (!isValidPassword(newPassword)) {
            return false;
        }

        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        return userDAO.updateUserPassword(userId, hashedPassword);
    }

    /**
     * Gets user by ID.
     */
    public Optional<User> getUserById(int id) {
        return userDAO.getUserById(id);
    }

    /**
     * Gets all users (for admin functionality).
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    // Validation methods
    private boolean isValidUsername(String username) {
        return username != null && username.matches("^[a-zA-Z0-9_]{3,50}$");
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }
}
