package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.CustomerDAO;
import com.frederic.bookrenting.model.Customer;
import com.frederic.bookrenting.util.DatabaseRepair;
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

@WebServlet("/customers")
public class CustomerServlet extends HttpServlet {
    private CustomerDAO customerDAO;

    public void init() {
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
                listCustomers(request, response);
            } else if ("new".equals(action)) {
                showNewForm(request, response);
            } else if ("edit".equals(action)) {
                showEditForm(request, response);
            } else if ("delete".equals(action)) {
                deleteCustomer(request, response);
            }
        } catch (SQLException e) {
            handleError(request, response, e, "retrieving customers");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        try {
            Customer customer = new Customer();
            customer.setName(name);
            customer.setEmail(email);
            customer.setPhone(phone);
            customer.setAddress(address);

            if (idStr == null || idStr.isEmpty()) {
                customerDAO.addCustomer(customer);
            } else {
                customer.setId(Integer.parseInt(idStr));
                customerDAO.updateCustomer(customer);
            }
            response.sendRedirect("customers");
        } catch (Exception e) {
            handleError(request, response, e, "saving customer");
        }
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response, Exception e, String context)
            throws ServletException, IOException {
        System.err.println("DEBUG: Error in " + context + ": " + e.getMessage());
        System.err.println("DEBUG: Error class: " + e.getClass().getName());
        String errorMsg = "<b>Error " + context + ":</b> " + e.getMessage();

        if (e.getMessage().toLowerCase().contains("foreign key constraint fails")
                || e.getMessage().toLowerCase().contains("integrity constraint violation")) {
            errorMsg = "<b>Cannot delete:</b> This customer is currently linked to rental records. Please return or remove all rentals associated with this customer before deleting.";
        } else if (e.getMessage().toLowerCase().contains("column") || e.getMessage().toLowerCase().contains("table")) {
            errorMsg += " <br><br><a href='books?action=repair' style='display:inline-block; padding:10px; background:#e67e22; color:white; text-decoration:none; border-radius:4px;'>CLICK HERE TO AUTO-REPAIR DATABASE SCHEMA</a>";
        }

        String action = request.getParameter("action");
        System.err.println("DEBUG: Action = " + action + ", will redirect to customers");
        if (action == null || "list".equals(action) || "delete".equals(action)) {
            // For list/delete errors, use session and redirect to avoid disappearing data
            request.getSession().setAttribute("error", errorMsg);
            System.err.println("DEBUG: Stored error in session, redirecting to 'customers'");
            response.sendRedirect("customers");
        } else {
            // For form errors, use request attribute to preserve form state if possible
            request.setAttribute("error", errorMsg);
            request.getRequestDispatcher("/WEB-INF/views/customers/form.jsp").forward(request, response);
        }
    }

    private void listCustomers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        System.out.println("DEBUG: listCustomers() called");
        List<Customer> listCustomers = customerDAO.getAllCustomers();
        System.out
                .println("DEBUG: Retrieved " + (listCustomers != null ? listCustomers.size() : "NULL") + " customers");
        if (listCustomers != null && !listCustomers.isEmpty()) {
            System.out.println("DEBUG: First customer: " + listCustomers.get(0).getName());
        }
        request.setAttribute("listCustomers", listCustomers);
        System.out.println("DEBUG: Set listCustomers attribute, forwarding to JSP");
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/customers/list.jsp");
        dispatcher.forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/customers/form.jsp");
        dispatcher.forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Customer existingCustomer = customerDAO.getCustomer(id);
            request.setAttribute("customer", existingCustomer);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/customers/form.jsp");
            dispatcher.forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("customers");
        }
    }

    private void deleteCustomer(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            customerDAO.deleteCustomer(id);
        } catch (NumberFormatException e) {
            // ignore
        }
        response.sendRedirect("customers");
    }
}
