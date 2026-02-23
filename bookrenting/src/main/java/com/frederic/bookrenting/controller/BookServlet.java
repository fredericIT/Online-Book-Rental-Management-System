package com.frederic.bookrenting.controller;

import com.frederic.bookrenting.dao.BookDAO;
import com.frederic.bookrenting.model.Book;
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

@WebServlet("/books")
public class BookServlet extends HttpServlet {
    private BookDAO bookDAO;

    public void init() {
        bookDAO = new BookDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");
        if ("repair".equals(action)) {
            String repairLog = DatabaseRepair.repairSchema();
            request.setAttribute("repairLog", repairLog);
        }

        try {
            if (action == null || "list".equals(action) || "repair".equals(action)) {
                listBooks(request, response);
            } else if ("new".equals(action)) {
                showNewForm(request, response);
            } else if ("edit".equals(action)) {
                showEditForm(request, response);
            } else if ("delete".equals(action)) {
                deleteBook(request, response);
            }
        } catch (SQLException e) {
            handleError(request, response, e, "retrieving books");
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
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String isbn = request.getParameter("isbn");
        String quantityStr = request.getParameter("quantity");

        try {
            if (quantityStr == null || quantityStr.trim().isEmpty()) {
                throw new Exception("Quantity is required");
            }
            int quantity = Integer.parseInt(quantityStr.trim());

            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbn);
            book.setQuantity(quantity);

            if (idStr == null || idStr.isEmpty()) {
                book.setAvailableQuantity(quantity);
                bookDAO.addBook(book);
            } else {
                int id = Integer.parseInt(idStr);
                book.setId(id);
                Book existing = bookDAO.getBook(id);
                if (existing != null) {
                    book.setAvailableQuantity(existing.getAvailableQuantity() + (quantity - existing.getQuantity()));
                } else {
                    book.setAvailableQuantity(quantity);
                }
                bookDAO.updateBook(book);
            }
            response.sendRedirect("books");
        } catch (Exception e) {
            handleError(request, response, e, "saving book");
        }
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response, Exception e, String context)
            throws ServletException, IOException {
        System.err.println("DEBUG: Error in " + context + ": " + e.getMessage());
        String errorMsg = "<b>Error " + context + ":</b> " + e.getMessage();

        if (e.getMessage().toLowerCase().contains("foreign key constraint fails")
                || e.getMessage().toLowerCase().contains("integrity constraint violation")) {
            errorMsg = "<b>Cannot delete:</b> This item is currently linked to other records (e.g., active rentals). Please return all books or remove linked data before deleting.";
        } else if (e.getMessage().toLowerCase().contains("column") || e.getMessage().toLowerCase().contains("table")
                || e.getMessage().toLowerCase().contains("field list")) {
            errorMsg += " <br><br><a href='books?action=repair' style='display:inline-block; padding:10px; background:#e67e22; color:white; text-decoration:none; border-radius:4px;'>CLICK HERE TO AUTO-REPAIR DATABASE SCHEMA</a>";
        }

        String action = request.getParameter("action");
        if (action == null || "list".equals(action) || "repair".equals(action) || "delete".equals(action)) {
            // For list/delete errors, use session and redirect to avoid disappearing data
            request.getSession().setAttribute("error", errorMsg);
            response.sendRedirect("books");
        } else {
            // For form errors, use request attribute to preserve form state if possible
            request.setAttribute("error", errorMsg);
            request.getRequestDispatcher("/WEB-INF/views/books/form.jsp").forward(request, response);
        }
    }

    private void listBooks(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        List<Book> listBooks = bookDAO.getAllBooks();
        System.out.println("DEBUG: listBooks size = " + (listBooks != null ? listBooks.size() : "null"));
        request.setAttribute("diag", "Retrieved " + (listBooks != null ? listBooks.size() : 0) + " books.");
        request.setAttribute("listBooks", listBooks);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/books/list.jsp");
        dispatcher.forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/books/form.jsp");
        dispatcher.forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Book existingBook = bookDAO.getBook(id);
            request.setAttribute("book", existingBook);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/books/form.jsp");
            dispatcher.forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("books");
        }
    }

    private void deleteBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException, SQLException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            bookDAO.deleteBook(id);
        } catch (NumberFormatException e) {
            // ignore
        }
        response.sendRedirect("books");
    }
}
