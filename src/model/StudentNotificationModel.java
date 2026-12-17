package model;

import java.time.LocalDate;

public class StudentNotificationModel {
    public final LocalDate date;
    public final String type;
    public final String message;

    public StudentNotificationModel(LocalDate date, String type, String message) {
        this.date = date;
        this.type = type;
        this.message = message;
    }
}