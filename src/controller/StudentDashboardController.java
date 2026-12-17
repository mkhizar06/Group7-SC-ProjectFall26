package controller;

import model.ApplicationFeedbackModel;
import model.ScholarshipApplicationModel;
import model.ScholarshipModel;
import model.StudentDashboardModel;
import model.StudentNotificationModel;
import model.UserModel;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentDashboardController {
    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipApplicationDraftRepository draftRepository;
    private final ScholarshipApplicationRepository applicationRepository;
    private final StudentActivityController activityController;

    public StudentDashboardController() {
        this(new ScholarshipRepository(), new ScholarshipApplicationDraftRepository(),
                new ScholarshipApplicationRepository());
    }

    public StudentDashboardController(ScholarshipRepository scholarshipRepository,
            ScholarshipApplicationDraftRepository draftRepository,
            ScholarshipApplicationRepository applicationRepository) {
        this.scholarshipRepository = scholarshipRepository;
        this.draftRepository = draftRepository;
        this.applicationRepository = applicationRepository;
        activityController = new StudentActivityController(
                scholarshipRepository, draftRepository, applicationRepository);
    }

    public StudentDashboardModel load(UserModel student) {
        List<String> notices = new ArrayList<>();
        List<ScholarshipModel> openScholarships = new ArrayList<>();
        List<ApplicationFeedbackModel> applications = new ArrayList<>();
        List<StudentNotificationModel> notifications = new ArrayList<>();
        ScholarshipApplicationModel draft = null;

        ScholarshipController scholarships = new ScholarshipController(scholarshipRepository);
        for (ScholarshipModel scholarship : scholarships.refresh()) {
            if ((scholarship.openingDate == null || !scholarship.openingDate.isAfter(LocalDate.now()))
                    && scholarship.deadline != null
                    && !scholarship.deadline.isBefore(LocalDate.now())) {
                openScholarships.add(scholarship);
            }
        }

        try {
            applications = applicationRepository.findByStudent(student.registrationNumber);
        } catch (IllegalStateException exception) {
            notices.add(exception.getMessage());
        }
        try {
            notifications = activityController.getNotifications(student);
            notifications.sort(Comparator.comparing((StudentNotificationModel item) -> item.date)
                    .reversed());
        } catch (IllegalStateException exception) {
            notices.add(exception.getMessage());
        }
        try {
            draft = draftRepository.load(student.registrationNumber);
        } catch (IllegalStateException exception) {
            notices.add(exception.getMessage());
        }

        String dataNotice = notices.isEmpty() ? "" : String.join(" ", notices);
        return new StudentDashboardModel(openScholarships, applications,
                notifications, draft, dataNotice);
    }
}