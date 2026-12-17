package model.advertise;

import java.time.LocalDate;

/** MVC Model: holds one scholarship advertisement and its publication state, without UI or JDBC code. */
public class ScholarshipAdvertisementModel {
    public static final int MIN_TITLE_LENGTH = 1;
    public static final int MAX_TITLE_LENGTH = 50;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;

    private String title;
    private String category;
    private String program;
    private String description;
    private LocalDate openingDate;
    private LocalDate applicationDeadline;
    private boolean published;
    private long databaseId;

    /** Model constructor: creates a new advertisement from the values supplied by a validated View. */
    public ScholarshipAdvertisementModel(String title, String category, String program,
                                    String description, LocalDate openingDate, LocalDate applicationDeadline) {
        this.title = normalize(title);
        this.category = normalize(category);
        this.program = normalize(program);
        this.description = normalize(description);
        this.openingDate = openingDate;
        this.applicationDeadline = applicationDeadline;
    }

    /** Model constructor: rebuilds an advertisement loaded from a database row by the repository. */
    public ScholarshipAdvertisementModel(
        long databaseId,
        String title,
        String category,
        String program,
        String description,
        LocalDate openingDate,
        LocalDate applicationDeadline,
        boolean published
    ) {
        this(title, category, program, description, openingDate, applicationDeadline);
        assignDatabaseId(databaseId);
        this.published = published;
    }

    /** Model state transition: marks the advertisement published so the repository can persist that state. */
    public void publish() {
        published = true;
    }

    /** Model state update: copies validated form data into this advertisement. */
    public void updateFrom(ScholarshipAdvertisementModel updatedAd) {
        // Model integrity check: do not copy missing edit data into this object.
        if (updatedAd == null) {
            throw new IllegalArgumentException("Updated advertisement details are required.");
        }
        title = updatedAd.title;
        category = updatedAd.category;
        program = updatedAd.program;
        description = updatedAd.description;
        openingDate = updatedAd.openingDate;
        applicationDeadline = updatedAd.applicationDeadline;
    }

    /** Model state transition: marks this advertisement unpublished and reports whether it changed. */
    public boolean unpublish() {
        if (!published) {
            return false;
        }
        published = false;
        return true;
    }

    /** Model query: reports whether the advertisement is currently published. */
    public boolean isPublished() {
        return published;
    }

    /** Model query: returns the database key assigned by the repository after insertion. */
    public long getDatabaseId() {
        return databaseId;
    }

    /** Model identity update: records the database-generated key returned by the repository. */
    public void assignDatabaseId(long databaseId) {
        // Model integrity check: the database-generated ID must be positive.
        if (databaseId <= 0) {
            throw new IllegalArgumentException("Database ID must be positive");
        }
        // Model integrity check: the identity of an existing Model cannot be replaced.
        if (this.databaseId != 0 && this.databaseId != databaseId) {
            throw new IllegalStateException("A different database ID is already assigned");
        }
        this.databaseId = databaseId;
    }

    /** Model rule: derives the display status from publication state and the application deadline. */
    public String getStatus() {
        if (!published) {
            return "Unpublished";
        }
        if (applicationDeadline == null) {
            return "Invalid";
        }
        return applicationDeadline.isBefore(LocalDate.now()) ? "Previous" : "Available";
    }

    /** Model query: provides the title for View display and repository persistence. */
    public String getTitle() {
        return title;
    }

    /** Model query: provides the category for View display and repository persistence. */
    public String getCategory() {
        return category;
    }

    /** Model query: provides the program for View display and repository persistence. */
    public String getProgram() {
        return program;
    }

    /** Model query: provides the description for View display and repository persistence. */
    public String getDescription() {
        return description;
    }

    /** Model query: provides the opening date for View display and repository persistence. */
    public LocalDate getOpeningDate() {
        return openingDate;
    }

    /** Model query: provides the deadline for View display and repository persistence. */
    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    /** Model helper: trims text values when an advertisement is created from form or database data. */
    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }
}