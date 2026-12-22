package repository;

import model.ScholarshipApplicationModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScholarshipApplicationDraftRepository {
    public void save(ScholarshipApplicationModel application) {
        String upsertDraft = "INSERT INTO scholarship_application_draft "
                + "(registration_number, applicant_name, email, phone_number, cgpa, category, "
                + "scholarship_title, income_range, statement_of_purpose) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                + "applicant_name = VALUES(applicant_name), email = VALUES(email), "
                + "phone_number = VALUES(phone_number), cgpa = VALUES(cgpa), "
                + "category = VALUES(category), scholarship_title = VALUES(scholarship_title), "
                + "income_range = VALUES(income_range), "
                + "statement_of_purpose = VALUES(statement_of_purpose)";
        String deleteDocuments = "DELETE FROM application_draft_document WHERE registration_number = ?";
        String insertDocument = "INSERT INTO application_draft_document "
            + "(registration_number, document_name, stored_path) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement draftStatement = connection.prepareStatement(upsertDraft)) {
                draftStatement.setString(1, application.registrationNumber);
                draftStatement.setString(2, application.applicantName);
                draftStatement.setString(3, application.email);
                draftStatement.setString(4, application.phoneNumber);
                draftStatement.setString(5, application.cgpa);
                draftStatement.setString(6, application.category);
                draftStatement.setString(7, nonNull(application.scholarshipTitle));
                draftStatement.setString(8, application.incomeRange);
                draftStatement.setString(9, application.statementOfPurpose);
                draftStatement.executeUpdate();

                try (PreparedStatement deleteStatement = connection.prepareStatement(deleteDocuments)) {
                    deleteStatement.setString(1, application.registrationNumber);
                    deleteStatement.executeUpdate();
                }

                try (PreparedStatement documentStatement = connection.prepareStatement(insertDocument)) {
                    for (model.SubmittedDocument document : application.documents) {
                        documentStatement.setString(1, application.registrationNumber);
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
            throw databaseError("Could not save application progress.", exception);
        }
    }

    public ScholarshipApplicationModel load(String registrationNumber) {
        String selectDraft = "SELECT registration_number, applicant_name, email, phone_number, cgpa, "
                + "category, scholarship_title, income_range, statement_of_purpose "
                + "FROM scholarship_application_draft WHERE registration_number = ?";
        String selectDocuments = "SELECT document_name, stored_path FROM application_draft_document "
                + "WHERE registration_number = ? ORDER BY draft_document_id";

        try (Connection connection = DatabaseConnection.open();
             PreparedStatement draftStatement = connection.prepareStatement(selectDraft)) {
            draftStatement.setString(1, registrationNumber);
            String applicantName;
            String email;
            String phoneNumber;
            String cgpa;
            String category;
            String scholarshipTitle;
            String incomeRange;
            String statementOfPurpose;
            try (ResultSet result = draftStatement.executeQuery()) {
                if (!result.next()) return null;
                applicantName = result.getString("applicant_name");
                email = result.getString("email");
                phoneNumber = result.getString("phone_number");
                cgpa = result.getString("cgpa");
                category = result.getString("category");
                scholarshipTitle = result.getString("scholarship_title");
                incomeRange = result.getString("income_range");
                statementOfPurpose = result.getString("statement_of_purpose");
            }

            List<model.SubmittedDocument> documents = new ArrayList<>();
            try (PreparedStatement documentStatement = connection.prepareStatement(selectDocuments)) {
                documentStatement.setString(1, registrationNumber);
                try (ResultSet results = documentStatement.executeQuery()) {
                    while (results.next()) {
                        documents.add(new model.SubmittedDocument(results.getString("document_name"),
                                results.getString("stored_path")));
                    }
                }
            }
            return new ScholarshipApplicationModel(applicantName, registrationNumber, email,
                    phoneNumber, cgpa, category, scholarshipTitle, incomeRange,
                    statementOfPurpose, documents);
        } catch (SQLException exception) {
            throw databaseError("Could not load application progress.", exception);
        }
    }

    public void delete(String registrationNumber) {
        String sql = "DELETE FROM scholarship_application_draft WHERE registration_number = ?";
        try (Connection connection = DatabaseConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, registrationNumber);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("Could not remove submitted application progress.", exception);
        }
    }

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }

    private static IllegalStateException databaseError(String message, SQLException cause) {
        System.err.println(message + " SQLState=" + cause.getSQLState()
                + " ErrorCode=" + cause.getErrorCode() + " Message=" + cause.getMessage());
        return new IllegalStateException(message + " Check the MySQL connection and database schema.", cause);
    }
}