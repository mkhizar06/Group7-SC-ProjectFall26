package model;

import java.time.LocalDate;

public class ScholarshipModel {
    public final int id;
    public final String title;
    public final String category;
    public final String program;
    public final String description;
    public final LocalDate openingDate;
    public final LocalDate deadline;

    public ScholarshipModel(int id, String title, String category, String program, String description,
                       LocalDate openingDate, LocalDate deadline) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.program = program;
        this.description = description;
        this.openingDate = openingDate;
        this.deadline = deadline;
    }
}