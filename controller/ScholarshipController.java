package controller;

import model.Scholarship;
import repository.ScholarshipRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScholarshipController {
    private final ScholarshipRepository repository;
    private List<Scholarship> allScholarships = new ArrayList<>();
    private List<Scholarship> visibleScholarships = new ArrayList<>();
    private String category = "All";
    private String program = "All";
    private String searchText = "";
    private String statusMessage = " ";

    public ScholarshipController(ScholarshipRepository repository) {
        this.repository = repository;
    }

    public List<Scholarship> refresh() {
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

    public List<Scholarship> setFilters(String category, String program, String searchText) {
        this.category = category;
        this.program = program;
        this.searchText = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
        return filter();
    }

    public List<Scholarship> getVisibleScholarships() {
        return new ArrayList<>(visibleScholarships);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    private List<Scholarship> filter() {
        visibleScholarships = new ArrayList<>();
        for (Scholarship scholarship : allScholarships) {
            boolean categoryMatches = "All".equals(category)
                    || scholarship.category.equalsIgnoreCase(category);
            boolean programMatches = "All".equals(program)
                    || scholarship.program.equalsIgnoreCase(program);
            boolean searchMatches = searchText.isEmpty()
                    || scholarship.title.toLowerCase(Locale.ROOT).contains(searchText);
            if (categoryMatches && programMatches && searchMatches) {
                visibleScholarships.add(scholarship);
            }
        }
        return getVisibleScholarships();
    }
}