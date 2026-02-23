package com.frederic.bookrenting.filter;

import com.frederic.bookrenting.model.User;
import com.frederic.bookrenting.model.Role;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/login", "/register", "/css", "/images", "/js", "/index.jsp", "/debug-data");

    private static final List<String> ADMIN_STAFF_PATHS = Arrays.asList(
            "/dashboard", "/books", "/customers", "/rentals");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        // Allow access to public paths
        boolean isPublic = PUBLIC_PATHS.stream().anyMatch(p -> path.startsWith(p) || path.equals("/"));
        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        Role userRole = Role.fromString(user.getRole());

        // Check management paths (Admin/Staff)
        boolean isManagementPath = ADMIN_STAFF_PATHS.stream().anyMatch(path::startsWith);
        if (isManagementPath) {
            if (userRole == Role.ADMIN || userRole == Role.STAFF) {
                chain.doFilter(request, response);
            } else {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/customer-dashboard");
            }
            return;
        }

        // Customer dashboard is for everyone logged in, but we can restrict
        // specifically if needed
        if (path.startsWith("/customer-dashboard")) {
            chain.doFilter(request, response);
            return;
        }

        chain.doFilter(request, response);
    }
}
