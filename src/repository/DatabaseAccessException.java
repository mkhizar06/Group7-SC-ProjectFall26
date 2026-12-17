package repository;

public class DatabaseAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Model persistence error: wraps a JDBC cause with a user-readable operation message. */
    public DatabaseAccessException(String message, Throwable cause) {
        super(withCauseMessage(message, cause), cause);
    }

    /** Model persistence error: represents a database operation failure without a JDBC cause. */
    public DatabaseAccessException(String message) {
        super(message);
    }

    /** Error helper: adds the database's diagnostic text while retaining the original cause. */
    private static String withCauseMessage(String message, Throwable cause) {
        if (cause == null || cause.getMessage() == null || cause.getMessage().isEmpty()) {
            return message;
        }
        return message + " Details: " + cause.getMessage();
    }
}
