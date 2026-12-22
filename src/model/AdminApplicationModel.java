package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AdminApplicationModel {
    public final long id;
    public final String trackingId;
    public final String registrationNumber;
    public final String applicantName;
    public final String email;
    public final String phoneNumber;
    public final String cgpa;
    public final String category;
    public final String scholarshipTitle;
    public final String incomeRange;
    public final String statementOfPurpose;
    public final LocalDateTime submittedAt;
    public final String status;
    public final String feedback;
    public final List<SubmittedDocument> documents;

    public AdminApplicationModel(long id, String trackingId, String registrationNumber,
            String applicantName, String email, String phoneNumber, String cgpa,
            String category, String scholarshipTitle, String incomeRange,
            String statementOfPurpose, LocalDateTime submittedAt, String status,
            String feedback, List<SubmittedDocument> documents) {
        this.id = id;
        this.trackingId = trackingId;
        this.registrationNumber = registrationNumber;
        this.applicantName = applicantName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.cgpa = cgpa;
        this.category = category;
        this.scholarshipTitle = scholarshipTitle;
        this.incomeRange = incomeRange;
        this.statementOfPurpose = statementOfPurpose;
        this.submittedAt = submittedAt;
        this.status = status;
        this.feedback = feedback == null ? "" : feedback;
        this.documents = Collections.unmodifiableList(new ArrayList<>(documents));
    }
}