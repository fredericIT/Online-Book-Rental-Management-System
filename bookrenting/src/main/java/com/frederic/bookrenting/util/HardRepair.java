package com.frederic.bookrenting.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

public class HardRepair {

    public static void main(String[] args) {
        System.out.println(repairSchemaHard());
    }

    public static String repairSchemaHard() {
        StringBuilder result = new StringBuilder();
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            result.append("Starting Hard Schema Repair...<br>");

            // Fix Books Table
            renameColumnIfExists(conn, stmt, "books", "book_id", "id", "INT AUTO_INCREMENT", result);
            ensureColumn(stmt, "books", "title", "VARCHAR(100) NOT NULL", result);
            ensureColumn(stmt, "books", "author", "VARCHAR(100) NOT NULL", result);
            ensureColumn(stmt, "books", "isbn", "VARCHAR(20)", result);
            ensureColumn(stmt, "books", "quantity", "INT NOT NULL DEFAULT 0", result);
            ensureColumn(stmt, "books", "available_quantity", "INT NOT NULL DEFAULT 0", result);

            // Fix Customers Table
            renameColumnIfExists(conn, stmt, "customers", "customer_id", "id", "INT AUTO_INCREMENT", result);
            renameColumnIfExists(conn, stmt, "customers", "full_name", "name", "VARCHAR(100) NOT NULL", result);
            ensureColumn(stmt, "customers", "email", "VARCHAR(100)", result);
            ensureColumn(stmt, "customers", "phone", "VARCHAR(20)", result);
            ensureColumn(stmt, "customers", "address", "TEXT", result);

            // Fix Users Table
            renameColumnIfExists(conn, stmt, "users", "user_id", "id", "INT AUTO_INCREMENT", result);
            ensureColumn(stmt, "users", "username", "VARCHAR(50) NOT NULL UNIQUE", result);
            ensureColumn(stmt, "users", "password", "VARCHAR(255) NOT NULL", result);
            modifyColumn(stmt, "users", "role", "VARCHAR(20) DEFAULT 'admin'", result);
            ensureColumn(stmt, "users", "customer_id", "INT NULL", result);
            modifyColumn(stmt, "books", "created_by", "INT NULL", result);
            modifyColumn(stmt, "customers", "registered_by", "INT NULL", result);

            // Fix Rentals Table
            renameColumnIfExists(conn, stmt, "rentals", "rental_id", "id", "INT AUTO_INCREMENT", result);
            ensureColumn(stmt, "rentals", "customer_id", "INT NOT NULL", result);
            ensureColumn(stmt, "rentals", "book_id", "INT NOT NULL", result);
            ensureColumn(stmt, "rentals", "rental_date", "DATE NOT NULL", result);
            ensureColumn(stmt, "rentals", "return_date", "DATE", result);
            ensureColumn(stmt, "rentals", "status", "VARCHAR(20) DEFAULT 'RENTED'", result);
            modifyColumn(stmt, "rentals", "rented_by", "INT NULL", result);

            result.append("<br><b>Hard schema repair completed successfully!</b>");
            return result.toString();
        } catch (SQLException e) {
            e.printStackTrace();
            return "<b>Hard schema repair failed:</b> " + e.getMessage();
        }
    }

    private static void renameColumnIfExists(Connection conn, Statement stmt, String table, String oldCol,
            String newCol, String definition, StringBuilder log) throws SQLException {
        if (columnExists(conn, table, oldCol) && !columnExists(conn, table, newCol)) {
            try {
                // Using CHANGE to rename and keep definition
                stmt.execute("ALTER TABLE " + table + " CHANGE " + oldCol + " " + newCol + " " + definition);
                log.append("- Renamed '").append(oldCol).append("' to '").append(newCol).append("' in '").append(table)
                        .append("'.<br>");
            } catch (SQLException e) {
                log.append("- Error renaming '").append(oldCol).append("' to '").append(newCol).append("': ")
                        .append(e.getMessage()).append("<br>");
            }
        } else if (!columnExists(conn, table, newCol)) {
            ensureColumn(stmt, table, newCol, definition, log);
        } else {
            log.append("- Column '").append(newCol).append("' already exists in '").append(table).append("'.<br>");
        }
    }

    private static void ensureColumn(Statement stmt, String table, String column, String definition,
            StringBuilder log) {
        try {
            stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            log.append("- Added missing column '").append(column).append("' to '").append(table).append("'.<br>");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1060 || e.getMessage().toLowerCase().contains("duplicate column")) {
                // ignore
            } else {
                log.append("- Info for '").append(column).append("' in '").append(table).append("': ")
                        .append(e.getMessage()).append("<br>");
            }
        }
    }

    private static void modifyColumn(Statement stmt, String table, String column, String definition,
            StringBuilder log) {
        try {
            stmt.execute("ALTER TABLE " + table + " MODIFY COLUMN " + column + " " + definition);
            log.append("- Modified column '").append(column).append("' in '").append(table).append("'.<br>");
        } catch (SQLException e) {
            log.append("- Error modifying '").append(column).append("' in '").append(table).append("': ")
                    .append(e.getMessage()).append("<br>");
        }
    }

    private static boolean columnExists(Connection conn, String table, String column) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, table, column)) {
            return rs.next();
        }
    }
}
