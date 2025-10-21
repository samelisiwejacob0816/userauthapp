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
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Handles user registration.
 * URL: /register
 * GET: Shows registration form
 * POST: Processes registration form
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(RegisterServlet.class.getName());
    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserService();
    }

    /**
     * Displays the registration form.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    /**
     * Processes registration form submission.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("=== REGISTER SERVLET CALLED ===");
        System.out.println("Context Path: " + request.getContextPath());
        System.out.println("Request URI: " + request.getRequestURI());

        // Get and sanitize form parameters
        String username = sanitizeInput(request.getParameter("username"));
        String email = sanitizeInput(request.getParameter("email"));
        String password = request.getParameter("password"); // Don't sanitize password
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = sanitizeInput(request.getParameter("fullName"));

        System.out.println("Username: " + username);
        System.out.println("Email: " + email);

        // Server-side validation
        if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty() ||
                fullName == null || fullName.trim().isEmpty()) {

            setErrorAndForward(request, response, "All fields are required");
            return;
        }

        // Check if passwords match
        if (!password.equals(confirmPassword)) {
            setErrorAndForward(request, response, "Passwords do not match");
            return;
        }

        // Check password strength
        if (password.length() < 8) {
            setErrorAndForward(request, response, "Password must be at least 8 characters long");
            return;
        }

        // Validate username format
        if (!username.matches("^[a-zA-Z0-9_]{3,50}$")) {
            setErrorAndForward(request, response,
                    "Username must be 3-50 characters and contain only letters, numbers, and underscores");
            return;
        }

        // Validate email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            setErrorAndForward(request, response, "Please enter a valid email address");
            return;
        }

        // Attempt to register user using service layer
        try {
            Optional<User> userOptional = userService.registerUser(username, email, password, fullName);

            if (userOptional.isPresent()) {
                // Registration successful - create session and redirect to profile
                User user = userOptional.get();
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setMaxInactiveInterval(30 * 60); // 30 minute session

                logger.info("User registered successfully: " + username);

                // Redirect to profile page (PRG pattern - Post-Redirect-Get)
                response.sendRedirect(request.getContextPath() + "/profile");
            } else {
                // Registration failed
                setErrorAndForward(request, response,
                        "Registration failed. Username or email may already exist.");
            }
        } catch (Exception e) {
            logger.severe("Error during user registration: " + e.getMessage());
            setErrorAndForward(request, response,
                    "An error occurred during registration. Please try again.");
        }
    }

    /**
     * Helper method to handle errors and forward back to form.
     */
    private void setErrorAndForward(HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("error", errorMessage);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    /**
     * Basic XSS protection by escaping HTML characters.
     */
    private String sanitizeInput(String input) {
        if (input == null) return null;
        return input.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;");
    }
}
