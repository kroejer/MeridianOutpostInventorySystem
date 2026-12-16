package org.meridianoutpost.dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Håndterer oprettelse af JDBC-forbindelser til MySQL-databasen.
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/meridian_outpost_inventory_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    // Åbner og returnerer en ny databaseforbindelse
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
