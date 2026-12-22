package repository.advertisements;

import repository.DatabaseConnection;
import repository.DatabaseAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.advertise.ScholarshipAdvertisementModel;

/** MVC Model persistence implementation: reads and writes advertisement Models through JDBC. */
public class JdbcScholarshipAdvertisementRepository
        implements ScholarshipAdvertisementRepository {
    private static final String SELECT_COLUMNS =
        "scholarship_id AS advertisement_id, title, category, program, description, opening_date, "
            + "deadline AS application_deadline";

    /** Model persistence read: loads database rows and maps them to advertisement Models. */
    @Override
    public List<ScholarshipAdvertisementModel> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM scholarship ORDER BY scholarship_id";
        List<ScholarshipAdvertisementModel> advertisements = new ArrayList<>();
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                advertisements.add(mapAdvertisement(results));
            }
            return advertisements;
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not load scholarship advertisements.", exception);
        }
    }

    /** Model persistence check: queries whether a Model's database ID still exists. */
    @Override
    public boolean contains(ScholarshipAdvertisementModel advertisement) {
        if (advertisement == null || advertisement.getDatabaseId() == 0) {
            return false;
        }
        String sql = "SELECT 1 FROM scholarship WHERE scholarship_id = ?";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, advertisement.getDatabaseId());
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not check the scholarship advertisement.", exception);
        }
    }

    /** Model persistence write: inserts new Models or updates existing rows and fails on database errors. */
    @Override
    public void save(ScholarshipAdvertisementModel advertisement) {
        if (advertisement == null) {
            throw new IllegalArgumentException("Scholarship advertisement is required.");
        }
        if (advertisement.getDatabaseId() == 0) {
            insert(advertisement);
        } else {
            update(advertisement);
        }
    }

    /** Model persistence write: removes the matching database row and reports whether it existed. */
    @Override
    public boolean delete(ScholarshipAdvertisementModel advertisement) {
        if (advertisement == null || advertisement.getDatabaseId() == 0) {
            return false;
        }
        String sql = "DELETE FROM scholarship WHERE scholarship_id = ?";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, advertisement.getDatabaseId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not delete the scholarship advertisement.", exception);
        }
    }

    /** Model persistence check: confirms one insert and a generated database ID before returning success. */
    private void insert(ScholarshipAdvertisementModel advertisement) {
        String sql = "INSERT INTO scholarship "
            + "(title, category, program, description, opening_date, deadline) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement =
                 connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAdvertisement(statement, advertisement);
            // Model persistence check: require MySQL to confirm exactly one inserted row.
            if (statement.executeUpdate() != 1) {
                throw new DatabaseAccessException(
                    "The database did not insert the scholarship advertisement."
                );
            }
            // Model persistence check: require the generated primary key before reporting success.
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new DatabaseAccessException(
                        "The database did not return an ID for the new advertisement."
                    );
                }
                advertisement.assignDatabaseId(generatedKeys.getLong(1));
            }
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not save the scholarship advertisement.", exception);
        }
    }

    /** Model persistence write: updates all stored fields for an existing advertisement row. */
    private void update(ScholarshipAdvertisementModel advertisement) {
        String sql = "UPDATE scholarship SET title = ?, category = ?, program = ?, "
            + "description = ?, opening_date = ?, deadline = ? "
            + "WHERE scholarship_id = ?";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAdvertisement(statement, advertisement);
            statement.setLong(7, advertisement.getDatabaseId());
            if (statement.executeUpdate() == 0) {
                throw new DatabaseAccessException("The scholarship advertisement was not found.");
            }
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not update the scholarship advertisement.", exception);
        }
    }

    /** JDBC helper: binds Model fields to the prepared statement in table-column order. */
    private void bindAdvertisement(
        PreparedStatement statement,
        ScholarshipAdvertisementModel advertisement
    ) throws SQLException {
        statement.setString(1, advertisement.getTitle());
        statement.setString(2, advertisement.getCategory());
        statement.setString(3, advertisement.getProgram());
        statement.setString(4, advertisement.getDescription());
        statement.setDate(5, advertisement.getOpeningDate() == null ? null
                : java.sql.Date.valueOf(advertisement.getOpeningDate()));
        statement.setDate(6, advertisement.getApplicationDeadline() == null ? null
                : java.sql.Date.valueOf(advertisement.getApplicationDeadline()));
    }

    /** JDBC mapper: converts the current result-set row into an advertisement Model. */
    private ScholarshipAdvertisementModel mapAdvertisement(ResultSet results) throws SQLException {
        java.sql.Date openingDate = results.getDate("opening_date");
        java.sql.Date deadline = results.getDate("application_deadline");
        return new ScholarshipAdvertisementModel(
            results.getLong("advertisement_id"),
            results.getString("title"),
            results.getString("category"),
            results.getString("program"),
            results.getString("description"),
            openingDate == null ? null : openingDate.toLocalDate(),
            deadline == null ? null : deadline.toLocalDate(),
            true
        );
    }
}
