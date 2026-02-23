package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.RentalDAO;
import com.frederic.bookrenting.model.Rental;
import com.frederic.bookrenting.model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/customer-dashboard")
public class CustomerDashboardServlet extends HttpServlet {
    private RentalDAO rentalDAO;

    public void init() {
        rentalDAO = new RentalDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");

        try {
            List<Rental> allRentals = rentalDAO.getAllRentals();
            List<Rental> customerRentals;

            if (user.getCustomerId() != null) {
                customerRentals = allRentals.stream()
                        .filter(r -> r.getCustomerId() == user.getCustomerId().intValue())
                        .collect(Collectors.toList());
            } else {
                // Return empty list for users not linked to a customer record
                customerRentals = new java.util.ArrayList<>();
            }

            request.setAttribute("rentals", customerRentals);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/customer_dashboard.jsp");
            dispatcher.forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
