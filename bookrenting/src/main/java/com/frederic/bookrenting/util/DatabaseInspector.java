package com.frederic.bookrenting.util;

import java.sql.*;

public class DatabaseInspector {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            String[] tables = { "users", "books", "customers", "rentals" };

            for (String table : tables) {
                System.out.println("--- Table: " + table + " ---");
                try (ResultSet rs = meta.getColumns(null, null, table, null)) {
                    while (rs.next()) {
                        System.out.println(
                                "Column: [" + rs.getString("COLUMN_NAME") + "] Type: " + rs.getString("TYPE_NAME"));
                    }
                }
                System.out.println();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
