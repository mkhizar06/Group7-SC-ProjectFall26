package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StudentDashboardModel {
    public final List<ScholarshipModel> openScholarships;
    public final List<ApplicationFeedbackModel> applications;
    public final List<StudentNotificationModel> notifications;
    public final ScholarshipApplicationModel draft;
    public final String dataNotice;

    public StudentDashboardModel(List<ScholarshipModel> openScholarships,
            List<ApplicationFeedbackModel> applications,
            List<StudentNotificationModel> notifications,
            ScholarshipApplicationModel draft, String dataNotice) {
        this.openScholarships = Collections.unmodifiableList(new ArrayList<>(openScholarships));
        this.applications = Collections.unmodifiableList(new ArrayList<>(applications));
        this.notifications = Collections.unmodifiableList(new ArrayList<>(notifications));
        this.draft = draft;
        this.dataNotice = dataNotice;
    }
}