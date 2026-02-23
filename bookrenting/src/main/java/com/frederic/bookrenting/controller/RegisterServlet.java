package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.UserDAO;
import com.frederic.bookrenting.model.User;
import com.frederic.bookrenting.model.Role;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO;

    public void init() {
        userDAO = new UserDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
        dispatcher.forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (username != null)
            username = username.trim();
        if (password != null)
            password = password.trim();
        if (confirmPassword != null)
            confirmPassword = confirmPassword.trim();

        if (password == null || confirmPassword == null || password.isEmpty() || !password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match");
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
            dispatcher.forward(request, response);
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        // Role selection from form
        String roleStr = request.getParameter("role");
        if (roleStr == null || roleStr.trim().isEmpty()) {
            roleStr = "CUSTOMER"; // Default fallback
        }

        Role role = Role.fromString(roleStr);
        user.setRole(role.name());

        System.out.println("DEBUG: RegisterServlet - attempting to register " + username + " with role " + role.name());

        if (userDAO.registerUser(user)) {
            System.out.println("DEBUG: RegisterServlet - Registration successful for " + username);
            response.sendRedirect("login?registered=true");
        } else {
            System.out.println("DEBUG: RegisterServlet - Registration failed for " + username);
            request.setAttribute("error", "Registration failed. Username might be taken or system error occurred.");
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
            dispatcher.forward(request, response);
        }
    }
}
