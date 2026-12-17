package model;

public final class AdminScholarshipModel {
    public final ScholarshipModel scholarship;
    public final int applicantCount;
    public final String status;

    public AdminScholarshipModel(ScholarshipModel scholarship, int applicantCount,
            String status) {
        this.scholarship = scholarship;
        this.applicantCount = applicantCount;
        this.status = status;
    }
}