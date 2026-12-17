package model.manage;

import java.time.LocalDate;
import model.advertise.ScholarshipAdvertisementModel;

/** Model value object containing the editable fields for one advertisement. */
public final class ScholarshipAdvertisementEditModel {
    private final String title;
    private final String category;
    private final String program;
    private final String description;
    private final LocalDate openingDate;
    private final LocalDate applicationDeadline;

    public ScholarshipAdvertisementEditModel(
        String title,
        String category,
        String program,
        String description,
        LocalDate openingDate,
        LocalDate applicationDeadline
    ) {
        this.title = title;
        this.category = category;
        this.program = program;
        this.description = description;
        this.openingDate = openingDate;
        this.applicationDeadline = applicationDeadline;
    }

    public ScholarshipAdvertisementModel toAdvertisementModel() {
        return new ScholarshipAdvertisementModel(
            title,
            category,
            program,
            description,
            openingDate,
            applicationDeadline
        );
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getProgram() {
        return program;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getOpeningDate() {
        return openingDate;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }
}
