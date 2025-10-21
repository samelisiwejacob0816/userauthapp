package org.sam.userauthapp.controller;

import org.sam.userauthapp.model.User;
import org.sam.userauthapp.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Handles user profile viewing and updating.
 *
 * URL: /profile
 * GET: Shows user profile
 * POST: Updates user profile
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserService userService;
    private static final Logger logger = Logger.getLogger(ProfileServlet.class.getName());
    @Override
    public void init() throws ServletException {
        this.userService = new UserService();
    }

    /**
     * Displays the user's profile page.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // Check if user is logged in (should be caught by filter, but double-check)
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Refresh user data from database to get latest information
        userService.getUserById(user.getId()).ifPresent(updatedUser -> {
            session.setAttribute("user", updatedUser);
        });

        request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
    }

    /**
     * Handles profile updates.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if ("updateProfile".equals(action)) {
            updateUserProfile(request, response, user);
        } else if ("updatePassword".equals(action)) {
            updateUserPassword(request, response, user);
        } else {
            setErrorAndForward(request, response, "Invalid action");
        }
    }

    /**
     * Updates user profile information (email, full name).
     */
    private void updateUserProfile(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        String email = sanitizeInput(request.getParameter("email"));
        String fullName = sanitizeInput(request.getParameter("fullName"));

        // Update user object
        user.setEmail(email);
        user.setFullName(fullName);

        // Save to database
        boolean success = userService.updateUserProfile(user);

        if (success) {
            // Update session with new user data
            request.getSession().setAttribute("user", user);
            request.setAttribute("success", "Profile updated successfully");
        } else {
            request.setAttribute("error", "Failed to update profile");
        }

        // Return to profile page
        doGet(request, response);
    }

    /**
     * Updates user password.
     */
    private void updateUserPassword(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        // Validate current password
        if (!userService.loginUser(user.getUsername(), currentPassword).isPresent()) {
            setErrorAndForward(request, response, "Current password is incorrect");
            return;
        }

        // Check if new passwords match
        if (!newPassword.equals(confirmPassword)) {
            setErrorAndForward(request, response, "New passwords do not match");
            return;
        }

        // Update password
        boolean success = userService.updateUserPassword(user.getId(), newPassword);

        if (success) {
            request.setAttribute("success", "Password updated successfully");
        } else {
            request.setAttribute("error", "Failed to update password");
        }

        doGet(request, response);
    }

    private void setErrorAndForward(HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("error", errorMessage);
        doGet(request, response);
    }

    private String sanitizeInput(String input) {
        if (input == null) return null;
        return input.replaceAll("<", "&lt;").replaceAll(">", "&gt;");
    }
}
