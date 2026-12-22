package repository;

import model.ApplicationFeedbackModel;
import model.AdminApplicationModel;
import model.ScholarshipApplicationModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ScholarshipApplicationRepository {
    public List<AdminApplicationModel> findAllForAdmin() {
        String sql = "SELECT a.application_id, a.tracking_id, a.registration_number, "
                + "a.applicant_name, a.email, a.phone_number, a.cgpa, a.category, "
                + "a.scholarship_title, a.income_range, a.statement_of_purpose, "
                + "a.submitted_at, a.status, a.feedback "
                + "FROM scholarship_application a ORDER BY a.submitted_at DESC";
        Map<Long, AdminApplicationModel> applications = new LinkedHashMap<>();
        try (Connection connection = DatabaseConnection.open();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                long id = results.getLong("application_id");
                applications.put(id, new AdminApplicationModel(id,
                        results.getString("tracking_id"),
                        results.getString("registration_number"),
                        results.getString("applicant_name"), results.getString("email"),
                        results.getString("phone_number"), results.getString("cgpa"),
                        results.getString("category"), results.getString("scholarship_title"),
                        results.getString("income_range"),
                        results.getString("statement_of_purpose"),
                        results.getTimestamp("submitted_at").toLocalDateTime(),
                        results.getString("status"), results.getString("feedback"),
                        new ArrayList<>()));
            }
            if (applications.isEmpty()) return new ArrayList<>();

            Map<Long, List<model.SubmittedDocument>> documents = new LinkedHashMap<>();
            String documentSql = "SELECT application_id, document_name, stored_path FROM application_document "
                    + "ORDER BY document_id";
            try (Statement documentStatement = connection.createStatement();
                 ResultSet documentResults = documentStatement.executeQuery(documentSql)) {
                while (documentResults.next()) {
                    long applicationId = documentResults.getLong("application_id");
                    if (applications.containsKey(applicationId)) {
                        documents.computeIfAbsent(applicationId, ignored -> new ArrayList<>())
                            .add(new model.SubmittedDocument(
                                documentResults.getString("document_name"),
                                documentResults.getString("stored_path")));
                    }
                }
            }

            List<AdminApplicationModel> result = new ArrayList<>();
            for (AdminApplicationModel app : applications.values()) {
                result.add(new AdminApplicationModel(app.id, app.trackingId,
                        app.registrationNumber, app.applicantName, app.email, app.phoneNumber,
                        app.cgpa, app.category, app.scholarshipTitle, app.incomeRange,
                        app.statementOfPurpose, app.submittedAt, app.status, app.feedback,
                        documents.getOrDefault(app.id, new ArrayList<>())));
            }
            return result;
        } catch (SQLException exception) {
            throw databaseError("Could not load applications for review.", exception);
        }
    }

    public void saveSubmission(String registrationNumber, ScholarshipApplicationModel application,
                               String trackingId) {
        String insertApplication = "INSERT INTO scholarship_application "
                + "(tracking_id, registration_number, applicant_name, email, phone_number, cgpa, "
                + "category, scholarship_title, income_range, statement_of_purpose, status, feedback) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Submitted', '')";
        String insertDocument = "INSERT INTO application_document "
            + "(application_id, document_name, stored_path) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement applicationStatement = connection.prepareStatement(
                        insertApplication, Statement.RETURN_GENERATED_KEYS)) {
                applicationStatement.setString(1, trackingId);
                applicationStatement.setString(2, registrationNumber);
                applicationStatement.setString(3, application.applicantName);
                applicationStatement.setString(4, application.email);
                applicationStatement.setString(5, application.phoneNumber);
                applicationStatement.setString(6, application.cgpa);
                applicationStatement.setString(7, application.category);
                applicationStatement.setString(8, application.scholarshipTitle);
                applicationStatement.setString(9, application.incomeRange);
                applicationStatement.setString(10, application.statementOfPurpose);
                applicationStatement.executeUpdate();

                long applicationId;
                try (ResultSet keys = applicationStatement.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("Application ID was not generated.");
                    applicationId = keys.getLong(1);
                }

                try (PreparedStatement documentStatement = connection.prepareStatement(insertDocument)) {
                    for (model.SubmittedDocument document : application.documents) {
                        documentStatement.setLong(1, applicationId);
                        documentStatement.setString(2, document.name);
                        documentStatement.setString(3, document.storedPath);
                        documentStatement.addBatch();
                    }
                    documentStatement.executeBatch();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseError("Could not save the submitted application.", exception);
        }
    }

    public List<ApplicationFeedbackModel> findByStudent(String registrationNumber) {
        String sql = "SELECT tracking_id, scholarship_title, category, submitted_at, feedback_at, "
                + "status, feedback FROM scholarship_application "
                + "WHERE registration_number = ? ORDER BY submitted_at DESC";
        List<ApplicationFeedbackModel> submissions = new ArrayList<>();
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, registrationNumber);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Timestamp submittedAt = results.getTimestamp("submitted_at");
                    Timestamp feedbackAt = results.getTimestamp("feedback_at");
                    submissions.add(new ApplicationFeedbackModel(
                            results.getString("tracking_id"),
                            results.getString("scholarship_title"),
                            results.getString("category"),
                            submittedAt.toLocalDateTime(),
                            feedbackAt == null ? null : feedbackAt.toLocalDateTime(),
                            results.getString("status"),
                            results.getString("feedback")));
                }
            }
            return submissions;
        } catch (SQLException exception) {
            throw databaseError("Could not load submitted applications.", exception);
        }
    }

    public void saveFeedback(String registrationNumber, String trackingId,
                             String status, String feedback) {
        String sql = "UPDATE scholarship_application SET status = ?, feedback = ?, feedback_at = ? "
                + "WHERE registration_number = ? AND tracking_id = ?";
        String savedFeedback = feedback == null ? "" : feedback;
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, savedFeedback);
            if (savedFeedback.trim().isEmpty()) {
                statement.setNull(3, Types.TIMESTAMP);
            } else {
                statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            }
            statement.setString(4, registrationNumber);
            statement.setString(5, trackingId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Submitted application was not found.");
            }
        } catch (SQLException exception) {
            throw databaseError("Could not save application feedback.", exception);
        }
    }

    private static IllegalStateException databaseError(String message, SQLException cause) {
        System.err.println(message + " SQLState=" + cause.getSQLState()
                + " ErrorCode=" + cause.getErrorCode() + " Message=" + cause.getMessage());
        return new IllegalStateException(message + " Check the MySQL connection and database schema.", cause);
    }
}