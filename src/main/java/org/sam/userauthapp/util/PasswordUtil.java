package org.sam.userauthapp.util;

import org.mindrot.jbcrypt.BCrypt;
import java.util.logging.Logger;

/**
 * Utility class for password hashing and verification using BCrypt.
 */
public class PasswordUtil {
    private static final Logger logger = Logger.getLogger(PasswordUtil.class.getName());

    /**
     * Hashes a plain text password using BCrypt.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        try {
            // BCrypt.gensalt() generates a salt and hashes the password
            String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
            logger.fine("Password hashed successfully");
            return hashedPassword;
        } catch (Exception e) {
            logger.severe("Error hashing password: " + e.getMessage());
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    /**
     * Verifies a plain text password against a stored hash.
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        try {
            boolean isVerified = BCrypt.checkpw(plainPassword, hashedPassword);

            if (isVerified) {
                logger.fine("Password verification successful");
            } else {
                logger.fine("Password verification failed");
            }

            return isVerified;
        } catch (Exception e) {
            logger.severe("Error verifying password: " + e.getMessage());
            return false;
        }
    }
}