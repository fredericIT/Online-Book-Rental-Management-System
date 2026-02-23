package com.frederic.bookrenting;

import com.frederic.bookrenting.dao.BookDAO;
import com.frederic.bookrenting.dao.CustomerDAO;
import com.frederic.bookrenting.dao.RentalDAO;
import com.frederic.bookrenting.dao.UserDAO;
import com.frederic.bookrenting.model.Book;
import com.frederic.bookrenting.model.Customer;
import com.frederic.bookrenting.model.Rental;
import com.frederic.bookrenting.model.User;
import com.frederic.bookrenting.util.DatabaseConnection;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VerificationTest {

    @Test
    @Order(1)
    public void testDatabaseConnection() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");
            System.out.println("Database Connection Successful!");
        }
    }

    @Test
    @Order(2)
    public void testUserAuthentication() throws SQLException {
        UserDAO userDAO = new UserDAO();
        User admin = userDAO.authenticate("admin", "admin123"); // Assuming SQL script inserted this
        assertNotNull(admin, "Admin user should exist");
        assertEquals("admin", admin.getUsername());
        System.out.println("User Authentication Successful!");
    }

    @Test
    @Order(3)
    public void testBookCRUD() throws SQLException {
        BookDAO bookDAO = new BookDAO();
        Book book = new Book(0, "Test Book", "Test Author", "12345", 5, 5);
        bookDAO.addBook(book); // This logic doesn't return ID easily without modification or query, strictly
                               // void in my DAO

        List<Book> books = bookDAO.getAllBooks();
        assertFalse(books.isEmpty(), "Books list should not be empty");

        Book lastBook = books.get(books.size() - 1);
        assertEquals("Test Book", lastBook.getTitle());

        // Cleanup
        bookDAO.deleteBook(lastBook.getId());
        System.out.println("Book CRUD Successful!");
    }

    @Test
    @Order(4)
    public void testCustomerCRUD() throws SQLException {
        CustomerDAO customerDAO = new CustomerDAO();
        Customer customer = new Customer(0, "Test Customer", "test@test.com", "123", "Addr");
        customerDAO.addCustomer(customer);

        List<Customer> customers = customerDAO.getAllCustomers();
        assertFalse(customers.isEmpty());

        Customer lastCustomer = customers.get(customers.size() - 1);
        assertEquals("Test Customer", lastCustomer.getName());

        // Cleanup
        customerDAO.deleteCustomer(lastCustomer.getId());
        System.out.println("Customer CRUD Successful!");
    }

    @Test
    @Order(5)
    public void testRentalFlow() throws SQLException {
        // Setup scenarios
        BookDAO bookDAO = new BookDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        RentalDAO rentalDAO = new RentalDAO();

        Book book = new Book(0, "Rental Book", "Auth", "999", 2, 2);
        bookDAO.addBook(book);
        int bookId = bookDAO.getAllBooks().stream()
                .filter(b -> b.getIsbn() != null && b.getIsbn().equals("999"))
                .findFirst().get().getId();

        Customer customer = new Customer(0, "Renter", "r@r.com", "111", "A");
        customerDAO.addCustomer(customer);
        int customerId = customerDAO.getAllCustomers().stream()
                .filter(c -> c.getEmail().equals("r@r.com"))
                .findFirst().get().getId();

        // Rent
        Rental rental = new Rental();
        rental.setBookId(bookId);
        rental.setCustomerId(customerId);
        rental.setRentalDate(Date.valueOf(LocalDate.now()));

        boolean rented = rentalDAO.rentBook(rental);
        assertTrue(rented, "Should rent successfully");

        // Verify quantity decreased
        Book rentedBook = bookDAO.getBook(bookId);
        assertEquals(1, rentedBook.getAvailableQuantity());

        // Return
        List<Rental> rentals = rentalDAO.getAllRentals();
        int rentalId = rentals.get(rentals.size() - 1).getId();

        boolean returned = rentalDAO.returnBook(rentalId, Date.valueOf(LocalDate.now()));
        assertTrue(returned);

        // Verify quantity restored
        Book returnedBook = bookDAO.getBook(bookId);
        assertEquals(2, returnedBook.getAvailableQuantity());

        // Cleanup
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM rentals WHERE book_id = ?")) {
            stmt.setInt(1, bookId);
            stmt.executeUpdate();
        }
        bookDAO.deleteBook(bookId);
        customerDAO.deleteCustomer(customerId);

        System.out.println("Rental Flow Successful!");
    }

    @Test
    @Order(6)
    public void testUserRegistration() throws SQLException {
        UserDAO userDAO = new UserDAO();

        // Ensure clean start
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE username = 'newadmin'")) {
            stmt.executeUpdate();
        }

        User newUser = new User();
        newUser.setUsername("newadmin");
        newUser.setPassword("password");

        boolean registered = userDAO.registerUser(newUser);
        assertTrue(registered, "User registration should succeed");

        User authenticated = userDAO.authenticate("newadmin", "password");
        assertNotNull(authenticated, "New user should be able to login");
        assertEquals("admin", authenticated.getRole());

        System.out.println("User Registration Successful!");

        // Cleanup
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE username = 'newadmin'")) {
            stmt.executeUpdate();
        }
    }

    @Test
    @Order(7)
    public void testCustomerAccess() throws SQLException {
        UserDAO userDAO = new UserDAO();

        // Clean start for customer
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE username = 'customer1'")) {
            stmt.executeUpdate();
        }

        User customerUser = new User();
        customerUser.setUsername("customer1");
        customerUser.setPassword("pass123");
        customerUser.setRole("customer");

        boolean registered = userDAO.registerUser(customerUser);
        assertTrue(registered, "Customer registration should succeed");

        User authenticated = userDAO.authenticate("customer1", "pass123");
        assertNotNull(authenticated, "Customer should be able to authenticate");
        assertEquals("customer", authenticated.getRole(), "Role should be 'customer'");

        System.out.println("Customer Access Verification Successful!");

        // Cleanup
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM users WHERE username = 'customer1'")) {
            stmt.executeUpdate();
        }
    }
}
