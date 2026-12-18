package repository;

import model.UserModel;
import model.UserAccountModel;
import model.PasswordHasher;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {
    private static final String FIND_BY_EMAIL =
            "SELECT `Name` AS name, `Email` AS email, `Password` AS password, "
            + "`Role` AS role, `Registration_No.` AS registration_number "
            + "FROM `Login` WHERE LOWER(`Email`) = LOWER(?) LIMIT 1";
        private static final String INSERT_STUDENT =
            "INSERT INTO `Login` (`Name`, `Email`, `Password`, `Role`, `Registration_No.`) "
                + "VALUES (?, ?, ?, 'Student', ?)";
    private static final String INSERT_ADMIN =
            "INSERT INTO `Login` (`Name`, `Email`, `Password`, `Role`, `Registration_No.`) "
                + "VALUES (?, ?, ?, 'Admin', ?)";
    private static final String ADMIN_SETUP_LOCK = "scholarshome_initial_admin_setup";

    private final String databaseUrl;
    private final String databaseUser;
    private final String databasePassword;

    public UserRepository() {
        this(DatabaseConnection.url(), DatabaseConnection.username(), DatabaseConnection.password());
    }

    public UserRepository(String databaseUrl, String databaseUser, String databasePassword) {
        this.databaseUrl = databaseUrl;
        this.databaseUser = databaseUser;
        this.databasePassword = databasePassword;
    }

    public Optional<UserAccountModel> findByEmail(String email) {
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             PreparedStatement statement = connection.prepareStatement(FIND_BY_EMAIL)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();

                UserModel user = new UserModel(
                        result.getString("email"),
                        result.getString("role"),
                        result.getString("name"),
                        result.getString("registration_number"));
                return Optional.of(new UserAccountModel(user, result.getString("password")));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to connect to the login database. Check MySQL and LOGIN_DB_URL, "
                            + "LOGIN_DB_USER, and LOGIN_DB_PASSWORD.",
                    exception);
        }
    }

    public boolean createStudent(String name, String email, String password,
            String registrationNumber) {
        String passwordHash = PasswordHasher.hash(password);
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setString(4, registrationNumber);
            statement.executeUpdate();
            return true;
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                return false;
            }
            throw new IllegalStateException(
                    "Unable to create the account. Check the login database connection and try again.",
                    exception);
        }
    }

    public boolean hasAdminAccount() {
        String sql = "SELECT 1 FROM `Login` WHERE LOWER(`Role`) = 'admin' LIMIT 1";
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next();
        } catch (SQLException exception) {
            throw databaseError("Unable to check administrator setup.", exception);
        }
    }

    public boolean createInitialAdmin(String name, String email, String password,
            String registrationNumber) {
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword)) {
            try (PreparedStatement lockStatement = connection.prepareStatement(
                    "SELECT GET_LOCK(?, 10)")) {
                lockStatement.setString(1, ADMIN_SETUP_LOCK);
                try (ResultSet lockResult = lockStatement.executeQuery()) {
                    if (!lockResult.next() || lockResult.getInt(1) != 1) {
                        throw new SQLException("Could not acquire the administrator setup lock.");
                    }
                }
            }

            try {
                if (hasAdminAccount(connection)) return false;
                try (PreparedStatement statement = connection.prepareStatement(INSERT_ADMIN)) {
                    statement.setString(1, name);
                    statement.setString(2, email);
                    statement.setString(3, PasswordHasher.hash(password));
                    statement.setString(4, registrationNumber);
                    statement.executeUpdate();
                    return true;
                }
            } finally {
                try (PreparedStatement releaseStatement = connection.prepareStatement(
                        "SELECT RELEASE_LOCK(?)")) {
                    releaseStatement.setString(1, ADMIN_SETUP_LOCK);
                    releaseStatement.executeQuery().close();
                } catch (SQLException ignored) {
                    // Closing the connection also releases the advisory lock.
                }
            }
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                return false;
            }
            throw databaseError("Unable to create the initial administrator account.", exception);
        }
    }

    private boolean hasAdminAccount(Connection connection) throws SQLException {
        String sql = "SELECT 1 FROM `Login` WHERE LOWER(`Role`) = 'admin' LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next();
        }
    }

    private IllegalStateException databaseError(String message, SQLException cause) {
        return new IllegalStateException(message + " Check the login database connection and schema.",
                cause);
    }
}