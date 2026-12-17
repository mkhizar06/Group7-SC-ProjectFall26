package repository.advertisements;

import database.DatabaseConnection;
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
        "advertisement_id, title, category, program, description, opening_date, "
            + "application_deadline, is_published";

    /** Model persistence read: loads database rows and maps them to advertisement Models. */
    @Override
    public List<ScholarshipAdvertisementModel> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM scholarship_advertisements "
            + "ORDER BY advertisement_id";
        List<ScholarshipAdvertisementModel> advertisements = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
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
        String sql = "SELECT 1 FROM scholarship_advertisements WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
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
        String sql = "DELETE FROM scholarship_advertisements WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, advertisement.getDatabaseId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DatabaseAccessException("Could not delete the scholarship advertisement.", exception);
        }
    }

    /** Model persistence check: confirms one insert and a generated database ID before returning success. */
    private void insert(ScholarshipAdvertisementModel advertisement) {
        String sql = "INSERT INTO scholarship_advertisements "
            + "(title, category, program, description, opening_date, application_deadline, is_published) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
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
        String sql = "UPDATE scholarship_advertisements SET title = ?, category = ?, program = ?, "
            + "description = ?, opening_date = ?, application_deadline = ?, is_published = ? "
            + "WHERE advertisement_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAdvertisement(statement, advertisement);
            statement.setLong(8, advertisement.getDatabaseId());
            statement.executeUpdate();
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
        statement.setDate(5, java.sql.Date.valueOf(advertisement.getOpeningDate()));
        statement.setDate(6, java.sql.Date.valueOf(advertisement.getApplicationDeadline()));
        statement.setBoolean(7, advertisement.isPublished());
    }

    /** JDBC mapper: converts the current result-set row into an advertisement Model. */
    private ScholarshipAdvertisementModel mapAdvertisement(ResultSet results) throws SQLException {
        return new ScholarshipAdvertisementModel(
            results.getLong("advertisement_id"),
            results.getString("title"),
            results.getString("category"),
            results.getString("program"),
            results.getString("description"),
            results.getDate("opening_date").toLocalDate(),
            results.getDate("application_deadline").toLocalDate(),
            results.getBoolean("is_published")
        );
    }
}
