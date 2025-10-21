package org.sam.userauthapp.controller;

import org.sam.userauthapp.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/login", "/register", "/css/", "/js/", "/WEB-INF/views/"
    );

    private static final List<String> ADMIN_PATHS = Arrays.asList(
            "/admin/"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization code - can be empty
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        boolean isPublicPath = PUBLIC_PATHS.stream().anyMatch(path::startsWith);
        boolean isAdminPath = ADMIN_PATHS.stream().anyMatch(path::startsWith);

        // Allow public paths without authentication
        if (isPublicPath || path.equals("/")) {
            chain.doFilter(request, response);
            return;
        }

        // For protected paths (including admin), check if user is logged in
        if (session == null || session.getAttribute("user") == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        // Check admin access for admin paths
        if (isAdminPath && !user.isAdmin()) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied. Admin privileges required.");
            return;
        }

        // User is authenticated and authorized
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup code - can be empty
    }
}