package com.frederic.bookrenting.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseRepair {

    public static String repairSchema() {
        StringBuilder result = new StringBuilder();
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            result.append("Starting comprehensive schema repair...<br>");

            // 1. Users Table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role VARCHAR(20) DEFAULT 'STAFF')");
            addColumnIfMissing(stmt, "users", "customer_id", "INT AFTER role", result);
            result.append("- Verified 'users' table.<br>");

            // 2. Books Table (Base)
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS books (id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(100) NOT NULL, author VARCHAR(100) NOT NULL)");
            result.append("- Verified 'books' table structure.<br>");

            // 3. Add Missing Columns to Books
            addColumnIfMissing(stmt, "books", "isbn", "VARCHAR(20) AFTER author", result);
            addColumnIfMissing(stmt, "books", "quantity", "INT NOT NULL DEFAULT 0 AFTER isbn", result);
            addColumnIfMissing(stmt, "books", "available_quantity", "INT NOT NULL DEFAULT 0 AFTER quantity", result);

            // 4. Customers Table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS customers (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(100), phone VARCHAR(20), address TEXT)");
            result.append("- Verified 'customers' table.<br>");

            // 5. Rentals Table
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS rentals (id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT NOT NULL, book_id INT NOT NULL, rental_date DATE NOT NULL, return_date DATE, status VARCHAR(20) DEFAULT 'RENTED', FOREIGN KEY (customer_id) REFERENCES customers(id), FOREIGN KEY (book_id) REFERENCES books(id))");
            result.append("- Verified 'rentals' table.<br>");

            // 6. Default Admin
            String hashedAdmin = PasswordUtil.hashPassword("admin123");
            String insertAdmin = "INSERT IGNORE INTO users (username, password, role) VALUES ('admin', '" + hashedAdmin
                    + "', 'ADMIN')";
            stmt.execute(insertAdmin);
            result.append("- Ensured 'admin' user exists with hashed password.<br>");

            result.append("<br><b>Schema repair completed successfully!</b>");
            return result.toString();
        } catch (SQLException e) {
            return "<b>Schema repair failed:</b> " + e.getMessage();
        }
    }

    private static void addColumnIfMissing(Statement stmt, String table, String column, String definition,
            StringBuilder log) {
        try {
            stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            log.append("- Added missing column '").append(column).append("' to '").append(table).append("'.<br>");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1060 || e.getMessage().toLowerCase().contains("duplicate column")) {
                log.append("- Column '").append(column).append("' already exists in '").append(table).append("'.<br>");
            } else {
                log.append("- Warning adding '").append(column).append("': ").append(e.getMessage()).append("<br>");
            }
        }
    }
}
