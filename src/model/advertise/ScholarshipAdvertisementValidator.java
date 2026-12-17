package model.advertise;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Model validation: applies advertisement domain rules before a controller persists the Model. */
public final class ScholarshipAdvertisementValidator {
    private static final List<String> VALID_CATEGORIES =
        Arrays.asList("Need-Based", "Merit-Based");
    private static final List<String> VALID_PROGRAMS =
        Arrays.asList("BS", "MS", "MPhil", "PhD");

    /** Utility constructor: prevents instances because validation is stateless. */
    private ScholarshipAdvertisementValidator() {
    }

    /**
     * Model validation: checks required values, allowed selections, text format, length, and dates.
     * Returns an empty string when the form input is valid, otherwise a user-facing error.
     */
    public static String validate(
        String title,
        String category,
        String program,
        String description,
        LocalDate openingDate,
        LocalDate applicationDeadline
    ) {
        String normalizedTitle = title == null ? "" : title.trim();
        // View format check: a title is required.
        if (normalizedTitle.isEmpty()) {
            return "Please enter the scholarship title";
        }
        if (normalizedTitle.length() < ScholarshipAdvertisementModel.MIN_TITLE_LENGTH) {
            return "Scholarship title must be at least "
                + ScholarshipAdvertisementModel.MIN_TITLE_LENGTH + " character";
        }
        // View format check: the title must contain a letter, not digits or symbols alone.
        if (!normalizedTitle.matches("(?s).*\\p{L}.*")) {
            return "Scholarship title must contain at least one letter";
        }
        // View format check: the title must fit the database column limit.
        if (normalizedTitle.length() > ScholarshipAdvertisementModel.MAX_TITLE_LENGTH) {
            return "Scholarship title must be "
                + ScholarshipAdvertisementModel.MAX_TITLE_LENGTH + " characters or fewer";
        }
        // View selection check: only the two supported categories can be submitted.
        if (!VALID_CATEGORIES.contains(category)) {
            return "Please select a valid scholarship category";
        }
        // View selection check: the program must be one of the offered programs.
        if (!VALID_PROGRAMS.contains(program)) {
            return "Please select a valid program";
        }

        String normalizedDescription = description == null ? "" : description.trim();
        // View format check: a description is required.
        if (normalizedDescription.isEmpty()) {
            return "Please enter the description";
        }
        // View format check: the description must contain a letter, not digits or symbols alone.
        if (!normalizedDescription.matches("(?s).*\\p{L}.*")) {
            return "Description must contain at least one letter";
        }
        // View format check: the description must fit the database column limit.
        if (normalizedDescription.length() > ScholarshipAdvertisementModel.MAX_DESCRIPTION_LENGTH) {
            return "Description must be "
                + ScholarshipAdvertisementModel.MAX_DESCRIPTION_LENGTH + " characters or fewer";
        }
        // View date check: an opening date is required.
        if (openingDate == null) {
            return "Please select an opening date";
        }
        // View date check: the opening date cannot be before today.
        if (openingDate.isBefore(LocalDate.now())) {
            return "Opening date cannot be in the past";
        }
        // View date check: an application deadline is required.
        if (applicationDeadline == null) {
            return "Please select a deadline";
        }
        // View date check: the application deadline must follow the opening date.
        if (!applicationDeadline.isAfter(openingDate)) {
            return "Deadline must be after the opening date";
        }
        return "";
    }
}
