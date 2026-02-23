package com.frederic.bookrenting.dao;

import com.frederic.bookrenting.model.Rental;
import com.frederic.bookrenting.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalDAO {

    public List<Rental> getAllRentals() throws SQLException {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT r.*, c.name as customer_name, b.title as book_title " +
                "FROM rentals r " +
                "JOIN customers c ON r.customer_id = c.id " +
                "JOIN books b ON r.book_id = b.id";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Rental rental = new Rental(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getInt("book_id"),
                        rs.getDate("rental_date"),
                        rs.getDate("return_date"),
                        rs.getString("status"));
                rental.setCustomerName(rs.getString("customer_name"));
                rental.setBookTitle(rs.getString("book_title"));
                rentals.add(rental);
            }
        }
        return rentals;
    }

    public boolean rentBook(Rental rental) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String checkSql = "SELECT available_quantity FROM books WHERE id = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setInt(1, rental.getBookId());
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next() && rs.getInt("available_quantity") > 0) {
                            String insertSql = "INSERT INTO rentals (customer_id, book_id, rental_date, status) VALUES (?, ?, ?, ?)";
                            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                                insertStmt.setInt(1, rental.getCustomerId());
                                insertStmt.setInt(2, rental.getBookId());
                                insertStmt.setDate(3, rental.getRentalDate());
                                insertStmt.setString(4, "RENTED");
                                insertStmt.executeUpdate();
                            }

                            String updateSql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE id = ?";
                            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                                updateStmt.setInt(1, rental.getBookId());
                                updateStmt.executeUpdate();
                            }

                            conn.commit();
                            return true;
                        }
                    }
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean returnBook(int rentalId, Date returnDate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String selectSql = "SELECT book_id, status FROM rentals WHERE id = ?";
                try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                    selectStmt.setInt(1, rentalId);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (rs.next() && "RENTED".equals(rs.getString("status"))) {
                            int bookId = rs.getInt("book_id");

                            String updateRentalSql = "UPDATE rentals SET return_date = ?, status = 'RETURNED' WHERE id = ?";
                            try (PreparedStatement updateRentalStmt = conn.prepareStatement(updateRentalSql)) {
                                updateRentalStmt.setDate(1, returnDate);
                                updateRentalStmt.setInt(2, rentalId);
                                updateRentalStmt.executeUpdate();
                            }

                            String updateBookSql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ?";
                            try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql)) {
                                updateBookStmt.setInt(1, bookId);
                                updateBookStmt.executeUpdate();
                            }

                            conn.commit();
                            return true;
                        }
                    }
                }
                conn.rollback();
                return false;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
