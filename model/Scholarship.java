package model;

import java.time.LocalDate;

public class Scholarship {
    public final int id;
    public final String title;
    public final String category;
    public final String program;
    public final String description;
    public final String eligibility;
    public final double amount;
    public final LocalDate deadline;

    public Scholarship(int id, String title, String category, String program, String description,
                       String eligibility, double amount, LocalDate deadline) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.program = program;
        this.description = description;
        this.eligibility = eligibility;
        this.amount = amount;
        this.deadline = deadline;
    }
}