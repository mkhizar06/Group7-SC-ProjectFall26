package repository;

import model.Scholarship;

import java.sql.Connection;
import java.sql.DriverManager;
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
        this(System.getenv().getOrDefault("SCHOLARSHIP_DB_URL",
                    "jdbc:mysql://localhost:3306/scholarship_db"),
                System.getenv().getOrDefault("SCHOLARSHIP_DB_USER", "root"),
                System.getenv().getOrDefault("SCHOLARSHIP_DB_PASSWORD", ""));
    }

    public ScholarshipRepository(String databaseUrl, String databaseUser, String databasePassword) {
        this.databaseUrl = databaseUrl;
        this.databaseUser = databaseUser;
        this.databasePassword = databasePassword;
    }

    public List<Scholarship> findActive() throws SQLException {
        String sql = "SELECT scholarship_id, title, category, program, description, eligibility, "
                   + "amount, deadline FROM scholarship WHERE status = 'ACTIVE' "
                   + "AND deadline >= CURDATE() ORDER BY deadline";
        List<Scholarship> scholarships = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(
                    databaseUrl, databaseUser, databasePassword);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                java.sql.Date deadline = results.getDate("deadline");
                scholarships.add(new Scholarship(
                        results.getInt("scholarship_id"),
                        results.getString("title"),
                        results.getString("category"),
                        results.getString("program"),
                        results.getString("description"),
                        results.getString("eligibility"),
                        results.getDouble("amount"),
                        deadline == null ? null : deadline.toLocalDate()));
            }
        }
        return scholarships;
    }

    public List<Scholarship> findDemoScholarships() {
        LocalDate today = LocalDate.now();
        List<Scholarship> scholarships = new ArrayList<>();
        scholarships.add(new Scholarship(1, "Need-Based BS Aid", "Need", "BS",
                "Financial support for BS students facing financial hardship.",
                "Enrolled in BS; family income below threshold; income documents required.",
                50000, today.plusDays(30)));
        scholarships.add(new Scholarship(2, "Merit Excellence Award", "Merit", "MS/MPhil",
                "Awarded to top performing MS/MPhil students.",
                "CGPA 3.5 or above; no active scholarship.", 80000, today.plusDays(45)));
        return scholarships;
    }
}