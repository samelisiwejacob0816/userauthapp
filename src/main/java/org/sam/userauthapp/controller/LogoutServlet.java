package org.sam.userauthapp.controller;

import org.sam.userauthapp.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Handles user logout.
 *
 * URL: /logout
 * POST: Invalidates session and logs user out
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(LogoutServlet.class.getName());

    /**
     * Handles logout request.
     * Invalidates the user session and redirects to login page.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            String username = "Unknown";
            if (session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                username = user.getUsername();
            }

            // Invalidate the session - this removes all session attributes
            session.invalidate();

            logger.info("User logged out: " + username);
        }

        // Redirect to login page with a message
        response.sendRedirect(request.getContextPath() + "/login?message=logout");
    }
}