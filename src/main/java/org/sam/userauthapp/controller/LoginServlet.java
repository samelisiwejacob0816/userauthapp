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
 * LoginServlet handles user authentication.
 * MVC Controller that processes login requests and manages user sessions.
 *
 * URL Pattern: /login
 * Handles both GET (show login form) and POST (process login) requests.
 */
@WebServlet("/login") // Maps this servlet to /login URL
public class LoginServlet extends HttpServlet {
    private UserService userService;
    private static final Logger logger = Logger.getLogger(LoginServlet.class.getName());
    /**
     * Servlet initialization method.
     * Called once when the servlet is first loaded by the container.
     * Initializes the service layer.
     */
    @Override
    public void init() throws ServletException {
        // Initialize service layer - this follows dependency injection principle
        this.userService = new UserService();
    }

    /**
     * Handles GET requests to display the login form.
     * Simply forwards to the login JSP page.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward to login.jsp view
        // Using forward instead of redirect to maintain request attributes
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    /**
     * Handles POST requests to process login form submission.
     * Validates credentials, creates session, and redirects based on user role.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get form parameters and sanitize input to prevent XSS attacks
        String username = sanitizeInput(request.getParameter("username"));
        String password = request.getParameter("password"); // Don't sanitize password

        // Input validation - check for empty fields
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            setErrorAndForward(request, response, "Username and password are required");
            return;
        }

        // Authenticate user using service layer
        Optional<User> userOptional = userService.loginUser(username, password);

        if (userOptional.isPresent()) {
            // Authentication successful - create user session
            User user = userOptional.get();
            HttpSession session = request.getSession();

            // Store user object in session for subsequent requests
            session.setAttribute("user", user);
            // Set session timeout (in seconds) - 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            logger.info("User logged in successfully: " + username);

            // Redirect based on user role (PRG pattern - Post-Redirect-Get)
            String redirectPath;
            if(user.isAdmin()) {
                redirectPath = "/admin/dashboard";
            }else{
                redirectPath = "/profile";
            }
            response.sendRedirect(request.getContextPath() + redirectPath);

        } else {
            // Authentication failed - show error message
            logger.warning("Failed login attempt for username: " + username);
            setErrorAndForward(request, response, "Invalid username or password");
        }
    }

    /**
     * Helper method to set error message and forward back to login page.
     * Encapsulates common error handling logic.
     */
    private void setErrorAndForward(HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        request.setAttribute("error", errorMessage);
        // Forward back to login page with error message
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    /**
     * Basic input sanitization to prevent XSS attacks.
     * Replaces potentially dangerous characters with HTML entities.
     */
    private String sanitizeInput(String input) {
        if (input == null) return null;
        // Basic XSS protection - escape HTML special characters
        return input.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;");
    }
}