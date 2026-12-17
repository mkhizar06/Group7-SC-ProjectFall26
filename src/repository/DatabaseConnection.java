package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection open() throws SQLException {
        return DriverManager.getConnection(url(), username(), password());
    }

    public static String url() {
        return setting("APP_DB_URL", setting("LOGIN_DB_URL",
                setting("SCHOLARSHIP_DB_URL", "jdbc:mysql://localhost:3306/Login")));
    }

    public static String username() {
        return setting("APP_DB_USER", setting("LOGIN_DB_USER",
                setting("SCHOLARSHIP_DB_USER", "root")));
    }

    public static String password() {
        return setting("APP_DB_PASSWORD", setting("LOGIN_DB_PASSWORD",
                setting("SCHOLARSHIP_DB_PASSWORD", "")));
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}