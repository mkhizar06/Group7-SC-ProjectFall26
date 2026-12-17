package repository;

import model.ScholarshipModel;
import model.AdminScholarshipModel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScholarshipRepository {
    private final String databaseUrl;
    private final String databaseUser;
    private final String databasePassword;

    public ScholarshipRepository() {
        this(DatabaseConnection.url(), DatabaseConnection.username(), DatabaseConnection.password());
    }

    public ScholarshipRepository(String databaseUrl, String databaseUser, String databasePassword) {
        this.databaseUrl = databaseUrl;
        this.databaseUser = databaseUser;
        this.databasePassword = databasePassword;
    }

    public List<ScholarshipModel> findActive() throws SQLException {
        String sql = "SELECT scholarship_id, title, category, program, description, eligibility, "
                   + "amount, opening_date, deadline FROM scholarship WHERE status = 'ACTIVE' "
                   + "AND deadline >= CURDATE() ORDER BY deadline";
        List<ScholarshipModel> scholarships = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                java.sql.Date openingDate = results.getDate("opening_date");
                java.sql.Date deadline = results.getDate("deadline");
                scholarships.add(new ScholarshipModel(
                        results.getInt("scholarship_id"),
                        results.getString("title"),
                        results.getString("category"),
                        results.getString("program"),
                        results.getString("description"),
                        results.getString("eligibility"),
                        results.getDouble("amount"),
                        openingDate == null ? null : openingDate.toLocalDate(),
                        deadline == null ? null : deadline.toLocalDate()));
            }
        }
        return scholarships;
    }

    public List<AdminScholarshipModel> findAllForAdmin() {
        String sql = "SELECT s.scholarship_id, s.title, s.category, s.program, s.description, "
                + "s.eligibility, s.amount, s.opening_date, s.deadline, s.status, "
                + "(SELECT COUNT(*) FROM scholarship_application a "
                + "WHERE a.scholarship_title = s.title) AS applicant_count "
                + "FROM scholarship s ORDER BY s.deadline, s.title";
        List<AdminScholarshipModel> scholarships = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                java.sql.Date openingDate = results.getDate("opening_date");
                java.sql.Date deadline = results.getDate("deadline");
                ScholarshipModel scholarship = new ScholarshipModel(
                        results.getInt("scholarship_id"), results.getString("title"),
                        results.getString("category"), results.getString("program"),
                        results.getString("description"), results.getString("eligibility"),
                        results.getDouble("amount"),
                        openingDate == null ? null : openingDate.toLocalDate(),
                        deadline == null ? null : deadline.toLocalDate());
                scholarships.add(new AdminScholarshipModel(scholarship,
                        results.getInt("applicant_count"), results.getString("status")));
            }
            return scholarships;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not load scholarships for administration.", exception);
        }
    }

    public void saveForAdmin(ScholarshipModel scholarship) {
        boolean insert = scholarship.id <= 0;
        String sql = insert
                ? "INSERT INTO scholarship (title, category, program, description, eligibility, "
                        + "amount, opening_date, deadline, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')"
                : "UPDATE scholarship SET title = ?, category = ?, program = ?, description = ?, "
                        + "eligibility = ?, amount = ?, opening_date = ?, deadline = ? "
                        + "WHERE scholarship_id = ?";
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, scholarship.title);
            statement.setString(2, scholarship.category);
            statement.setString(3, scholarship.program);
            statement.setString(4, scholarship.description);
            statement.setString(5, scholarship.eligibility);
            statement.setDouble(6, scholarship.amount);
            statement.setDate(7, scholarship.openingDate == null ? null
                    : java.sql.Date.valueOf(scholarship.openingDate));
            statement.setDate(8, scholarship.deadline == null ? null
                    : java.sql.Date.valueOf(scholarship.deadline));
            if (!insert) statement.setInt(9, scholarship.id);
            if (statement.executeUpdate() == 0 && !insert) {
                throw new IllegalStateException("Scholarship was not found.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save the scholarship.", exception);
        }
    }

    public List<ScholarshipModel> findDemoScholarships() {
        LocalDate today = LocalDate.now();
        List<ScholarshipModel> scholarships = new ArrayList<>();
        scholarships.add(new ScholarshipModel(1, "Need-Based BS Aid", "Need", "BS",
                "Financial support for BS students facing financial hardship.",
                "Enrolled in BS; family income below threshold; income documents required.",
                50000, today.minusDays(5), today.plusDays(30)));
        scholarships.add(new ScholarshipModel(2, "Merit Excellence Award", "Merit", "MS/MPhil",
                "Awarded to top performing MS/MPhil students.",
                "CGPA 3.5 or above; no active scholarship.", 80000,
                today.plusDays(10), today.plusDays(45)));
        return scholarships;
    }
}