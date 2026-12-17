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
}