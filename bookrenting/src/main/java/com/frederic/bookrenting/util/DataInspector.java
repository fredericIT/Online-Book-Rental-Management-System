package com.frederic.bookrenting.util;

import java.sql.*;

public class DataInspector {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            System.out.println("--- Users Table Content ---");
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        System.out.print(meta.getColumnName(i) + ": " + rs.getObject(i) + " | ");
                    }
                    System.out.println();
                }
            }

            System.out.println("\n--- Books Table Content ---");
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        System.out.print(meta.getColumnName(i) + ": " + rs.getObject(i) + " | ");
                    }
                    System.out.println();
                }
            }

            System.out.println("\n--- Tables with ENUMs ---");
            // Check ENUM definition for users.role
            try (ResultSet rs = stmt.executeQuery("SHOW COLUMNS FROM users LIKE 'role'")) {
                if (rs.next()) {
                    System.out.println("users.role Type: " + rs.getString("Type"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
