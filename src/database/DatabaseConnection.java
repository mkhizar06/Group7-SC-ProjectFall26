package database;

import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnection {
    /** Utility constructor: prevents instances because the connection provider is static. */
    private DatabaseConnection() {
    }

    /** Compatibility entry point delegated to the application's shared connection provider. */
    public static Connection getConnection() throws SQLException {
        return repository.DatabaseConnection.open();
    }
}
