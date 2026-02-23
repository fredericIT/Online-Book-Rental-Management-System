package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.BookDAO;
import com.frederic.bookrenting.dao.CustomerDAO;
import com.frederic.bookrenting.dao.RentalDAO;
import com.frederic.bookrenting.model.Book;
import com.frederic.bookrenting.model.Customer;
import com.frederic.bookrenting.model.Rental;
import com.frederic.bookrenting.util.DatabaseRepair;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/rentals")
public class RentalServlet extends HttpServlet {
    private RentalDAO rentalDAO;
    private BookDAO bookDAO;
    private CustomerDAO customerDAO;

    public void init() {
        rentalDAO = new RentalDAO();
        bookDAO = new BookDAO();
        customerDAO = new CustomerDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if (action == null || "list".equals(action)) {
                listRentals(request, response);
            } else if ("new".equals(action)) {
                showNewForm(request, response);
            } else if ("return".equals(action)) {
                returnBook(request, response);
            }
        } catch (SQLException e) {
            handleError(request, response, e, "retrieving rentals");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        try {
            int customerId = Integer.parseInt(request.getParameter("customerId"));
            int bookId = Integer.parseInt(request.getParameter("bookId"));
            Date rentalDate = Date.valueOf(LocalDate.now());

            Rental rental = new Rental();
            rental.setCustomerId(customerId);
            rental.setBookId(bookId);
            rental.setRentalDate(rentalDate);
            rental.setStatus("RENTED");

            boolean success = rentalDAO.rentBook(rental);
            if (!success) {
                request.setAttribute("error", "Failed to rent book. Possibly out of stock.");
                showNewForm(request, response);
                return;
            }
            response.sendRedirect("rentals");
        } catch (Exception e) {
            handleError(request, response, e, "creating rental");
        }
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response, Exception e, String context)
            throws ServletException, IOException {
        System.err.println("DEBUG: Error in " + context + ": " + e.getMessage());
        String errorMsg = "<b>Error " + context + ":</b> " + e.getMessage();
        if (e.getMessage().toLowerCase().contains("column") || e.getMessage().toLowerCase().contains("table")) {
            errorMsg += " <br><br><a href='books?action=repair' style='display:inline-block; padding:10px; background:#e67e22; color:white; text-decoration:none; border-radius:4px;'>CLICK HERE TO AUTO-REPAIR DATABASE SCHEMA</a>";
        }

        String action = request.getParameter("action");
        if (action == null || "list".equals(action) || "return".equals(action)) {
            // For list/return errors, use session and redirect to avoid disappearing data
            request.getSession().setAttribute("error", errorMsg);
            response.sendRedirect("rentals");
        } else {
            // For form errors, use session and redirect back to the 'new' form
            request.getSession().setAttribute("error", errorMsg);
            response.sendRedirect("rentals?action=new");
        }
    }

    private void listRentals(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        List<Rental> listRentals = rentalDAO.getAllRentals();
        request.setAttribute("listRentals", listRentals);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/rentals/list.jsp");
        dispatcher.forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        List<Book> listBooks = bookDAO.getAllBooks();
        List<Customer> listCustomers = customerDAO.getAllCustomers();
        request.setAttribute("listBooks", listBooks);
        request.setAttribute("listCustomers", listCustomers);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/rentals/form.jsp");
        dispatcher.forward(request, response);
    }

    private void returnBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Date returnDate = Date.valueOf(LocalDate.now());
            rentalDAO.returnBook(id, returnDate);
        } catch (NumberFormatException e) {
            // ignore
        }
        response.sendRedirect("rentals");
    }
}
