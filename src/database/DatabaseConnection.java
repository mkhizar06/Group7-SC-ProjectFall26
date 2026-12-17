package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DATABASE_URL =
        "jdbc:mysql://127.0.0.1:3307/scholars_home";

    /** Utility constructor: prevents instances because the connection provider is static. */
    private DatabaseConnection() {
    }

    /** Model persistence utility: opens MySQL using credentials from local environment variables. */
    public static Connection getConnection() throws SQLException {
        String username = System.getenv("SCHOLARSHOME_DB_USER");
        String password = System.getenv("SCHOLARSHOME_DB_PASSWORD");
        if (username == null || username.trim().isEmpty()) {
            throw new SQLException("Set the SCHOLARSHOME_DB_USER environment variable.");
        }
        return DriverManager.getConnection(
            DATABASE_URL,
            username.trim(),
            password == null ? "" : password
        );
    }
}
