package controller;

import model.ScholarshipModel;
import repository.ScholarshipRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScholarshipController {
    private final ScholarshipRepository repository;
    private List<ScholarshipModel> allScholarships = new ArrayList<>();
    private List<ScholarshipModel> visibleScholarships = new ArrayList<>();
    private String category = "All";
    private String program = "All";
    private String searchText = "";
    private String statusMessage = " ";

    public ScholarshipController(ScholarshipRepository repository) {
        this.repository = repository;
    }

    public List<ScholarshipModel> refresh() {
        try {
            allScholarships = repository.findActive();
            statusMessage = "Loaded " + allScholarships.size() + " active scholarship(s).";
        } catch (SQLException exception) {
            allScholarships = repository.findDemoScholarships();
            statusMessage = "Database unavailable - showing sample data. ("
                    + exception.getMessage() + ")";
        }
        return filter();
    }

    public List<ScholarshipModel> setFilters(String category, String program, String searchText) {
        this.category = category;
        this.program = program;
        this.searchText = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
        return filter();
    }

    public List<ScholarshipModel> getVisibleScholarships() {
        return new ArrayList<>(visibleScholarships);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    private List<ScholarshipModel> filter() {
        visibleScholarships = new ArrayList<>();
        for (ScholarshipModel scholarship : allScholarships) {
            boolean categoryMatches = "All".equals(category)
                    || scholarship.category.equalsIgnoreCase(category);
            boolean programMatches = "All".equals(program)
                    || scholarship.program.equalsIgnoreCase(program);
            boolean searchMatches = searchText.isEmpty()
                    || matchesSearch(scholarship, searchText);
            if (categoryMatches && programMatches && searchMatches) {
                visibleScholarships.add(scholarship);
            }
        }
        return getVisibleScholarships();
    }

    private boolean matchesSearch(ScholarshipModel scholarship, String searchText) {
        String[] fields = {
                scholarship.title,
                scholarship.category,
                scholarship.program,
                scholarship.description,
                scholarship.eligibility,
                scholarship.openingDate == null ? "" : scholarship.openingDate.toString(),
                scholarship.deadline == null ? "" : scholarship.deadline.toString()
        };

        for (String field : fields) {
            if (field != null
                    && field.toLowerCase(Locale.ROOT).contains(searchText)) {
                return true;
            }
        }
        return false;
    }
}