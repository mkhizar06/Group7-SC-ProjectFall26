package controller;

import model.ApplicationFeedbackModel;
import model.ScholarshipApplicationModel;
import model.ScholarshipModel;
import model.StudentNotificationModel;
import model.UserModel;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentActivityController {
    private static final int OPENING_REMINDER_DAYS = 14;
    private static final int DEADLINE_REMINDER_DAYS = 30;

    private final ScholarshipRepository scholarshipRepository;
    private final ScholarshipApplicationDraftRepository draftRepository;
    private final ScholarshipApplicationRepository applicationRepository;

    public StudentActivityController() {
        this(new ScholarshipRepository(), new ScholarshipApplicationDraftRepository(),
                new ScholarshipApplicationRepository());
    }

    public StudentActivityController(ScholarshipRepository scholarshipRepository,
                                     ScholarshipApplicationDraftRepository draftRepository,
                                     ScholarshipApplicationRepository applicationRepository) {
        this.scholarshipRepository = scholarshipRepository;
        this.draftRepository = draftRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<StudentNotificationModel> getNotifications(UserModel student) {
        LocalDate today = LocalDate.now();
        ScholarshipApplicationModel draft = draftRepository.load(student.registrationNumber);
        List<ApplicationFeedbackModel> submissions =
                applicationRepository.findByStudent(student.registrationNumber);
        List<StudentNotificationModel> notifications = new ArrayList<>();

        for (ApplicationFeedbackModel submission : submissions) {
            if (!submission.feedback.trim().isEmpty()) {
                notifications.add(new StudentNotificationModel(
                    (submission.feedbackAt == null ? submission.submittedAt : submission.feedbackAt)
                        .toLocalDate(), "Application feedback",
                        "New feedback is available for " + submission.scholarshipTitle
                                + " (" + submission.trackingId + ")."));
            }
        }

        List<ScholarshipModel> scholarships = new ScholarshipController(scholarshipRepository).refresh();
        boolean draftScholarshipFound = false;
        for (ScholarshipModel scholarship : scholarships) {
            boolean hasDraft = draft != null && scholarship.title.equals(draft.scholarshipTitle);
            draftScholarshipFound |= hasDraft;

            if (scholarship.openingDate != null) {
                long daysUntilOpening = ChronoUnit.DAYS.between(today, scholarship.openingDate);
                if (daysUntilOpening >= 0 && daysUntilOpening <= OPENING_REMINDER_DAYS) {
                    notifications.add(new StudentNotificationModel(scholarship.openingDate,
                            "Scholarship opening", scholarship.title + " opens in "
                            + daysUntilOpening + " day(s)."));
                }
            }

            if (scholarship.deadline != null) {
                long daysUntilDeadline = ChronoUnit.DAYS.between(today, scholarship.deadline);
                if (daysUntilDeadline >= 0
                    && (daysUntilDeadline <= DEADLINE_REMINDER_DAYS || hasDraft)) {
                    String message = "The deadline for " + scholarship.title + " is in "
                            + daysUntilDeadline + " day(s).";
                    if (hasDraft) message += " Your saved application progress is ready to continue.";
                    notifications.add(new StudentNotificationModel(scholarship.deadline,
                            hasDraft ? "Saved application" : "Scholarship deadline", message));
                }
            }
        }

        if (draft != null && !draftScholarshipFound) {
            notifications.add(new StudentNotificationModel(today, "Saved application",
                    "Your saved application for " + draft.scholarshipTitle
                            + " could not be matched to an active scholarship. Check its current status."));
        }

        notifications.sort(Comparator.comparing(notification -> notification.date));
        return notifications;
    }

    public List<ApplicationFeedbackModel> getFeedback(UserModel student) {
        List<ApplicationFeedbackModel> applications = new ArrayList<>(
                applicationRepository.findByStudent(student.registrationNumber));
        ScholarshipApplicationModel draft = draftRepository.load(student.registrationNumber);
        if (draft != null && applications.stream().noneMatch(application ->
                application.scholarshipTitle.equals(draft.scholarshipTitle))) {
            applications.add(0, new ApplicationFeedbackModel("", draft.scholarshipTitle,
                    draft.category, null, null, "Draft", ""));
        }
        return applications;
    }
}