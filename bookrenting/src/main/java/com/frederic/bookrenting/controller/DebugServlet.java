package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.BookDAO;
import com.frederic.bookrenting.dao.CustomerDAO;
import com.frederic.bookrenting.model.Book;
import com.frederic.bookrenting.model.Customer;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/debug-data")
public class DebugServlet extends HttpServlet {
    private BookDAO bookDAO = new BookDAO();
    private CustomerDAO customerDAO = new CustomerDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><body><h1>Debug Data</h1>");
        try {
            List<Book> books = bookDAO.getAllBooks();
            out.println("<p>Books count: " + (books != null ? books.size() : "NULL") + "</p>");
            if (books != null) {
                for (Book b : books) {
                    out.println("<li>" + b.getId() + ": " + b.getTitle() + "</li>");
                }
            }

            List<Customer> customers = customerDAO.getAllCustomers();
            out.println("<p>Customers count: " + (customers != null ? customers.size() : "NULL") + "</p>");
        } catch (Exception e) {
            out.println("<p>Error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
        out.println("</body></html>");
    }
}
