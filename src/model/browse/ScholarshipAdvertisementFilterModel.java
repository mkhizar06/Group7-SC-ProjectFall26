package model.browse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import model.advertise.ScholarshipAdvertisementModel;

/** Model query criteria used to select visible available or previous advertisements. */
public final class ScholarshipAdvertisementFilterModel {
    private final String titleQuery;
    private final String category;
    private final String program;
    private final LocalDate openingDate;
    private final LocalDate applicationDeadline;
    private final boolean showPreviousAdvertisements;

    public ScholarshipAdvertisementFilterModel(
        String titleQuery,
        String category,
        String program,
        LocalDate openingDate,
        LocalDate applicationDeadline,
        boolean showPreviousAdvertisements
    ) {
        this.titleQuery = normalize(titleQuery).toLowerCase(Locale.ROOT);
        this.category = normalizeOptional(category);
        this.program = normalizeOptional(program);
        this.openingDate = openingDate;
        this.applicationDeadline = applicationDeadline;
        this.showPreviousAdvertisements = showPreviousAdvertisements;
    }

    public boolean matches(ScholarshipAdvertisementModel advertisement, LocalDate today) {
        if (advertisement == null || today == null
            || !advertisement.isPublished()
            || advertisement.getApplicationDeadline() == null) {
            return false;
        }

        boolean isPrevious =
            advertisement.getApplicationDeadline().isBefore(today);
        String title = normalize(advertisement.getTitle()).toLowerCase(Locale.ROOT);
        return isPrevious == showPreviousAdvertisements
            && title.contains(titleQuery)
            && (category == null || category.equals(advertisement.getCategory()))
            && (program == null || program.equals(advertisement.getProgram()))
            && (openingDate == null || openingDate.equals(advertisement.getOpeningDate()))
            && (applicationDeadline == null
                || applicationDeadline.equals(advertisement.getApplicationDeadline()));
    }

    public List<ScholarshipAdvertisementModel> filter(
        List<ScholarshipAdvertisementModel> advertisements,
        LocalDate today
    ) {
        if (advertisements == null) {
            throw new IllegalArgumentException("Scholarship advertisements are required.");
        }
        if (today == null) {
            throw new IllegalArgumentException("The current date is required.");
        }

        List<ScholarshipAdvertisementModel> matches = new ArrayList<>();
        for (ScholarshipAdvertisementModel advertisement : advertisements) {
            if (matches(advertisement, today)) {
                matches.add(advertisement);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalizeOptional(String value) {
        String normalized = normalize(value);
        return normalized.isEmpty() ? null : normalized;
    }
}
