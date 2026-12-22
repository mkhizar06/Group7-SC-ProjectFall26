package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScholarshipApplicationModel {
    public final String applicantName;
    public final String registrationNumber;
    public final String email;
    public final String phoneNumber;
    public final String cgpa;
    public final String category;
    public final String scholarshipTitle;
    public final String incomeRange;
    public final String statementOfPurpose;
    public final List<SubmittedDocument> documents;

    public ScholarshipApplicationModel(String applicantName, String registrationNumber, String email,
                                  String phoneNumber, String cgpa, String category,
                                  String scholarshipTitle, String incomeRange,
                                  String statementOfPurpose, List<SubmittedDocument> documents) {
        this.applicantName = applicantName;
        this.registrationNumber = registrationNumber;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.cgpa = cgpa;
        this.category = category;
        this.scholarshipTitle = scholarshipTitle;
        this.incomeRange = incomeRange;
        this.statementOfPurpose = statementOfPurpose;
        this.documents = Collections.unmodifiableList(new ArrayList<>(documents));
    }
}