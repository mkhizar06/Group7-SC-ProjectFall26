package controller;

import model.AdminApplicationModel;
import model.AdminScholarshipModel;
import model.ScholarshipModel;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class AdminManagementController {
    private static final Set<String> APPLICATION_STATUSES = Set.of(
            "Submitted", "Under Review", "Shortlisted", "Approved", "Rejected");
    private final ScholarshipApplicationRepository applicationRepository;
    private final ScholarshipRepository scholarshipRepository;

    public AdminManagementController() {
        this(new ScholarshipApplicationRepository(), new ScholarshipRepository());
    }

    public AdminManagementController(ScholarshipApplicationRepository applicationRepository,
            ScholarshipRepository scholarshipRepository) {
        this.applicationRepository = applicationRepository;
        this.scholarshipRepository = scholarshipRepository;
    }

    public List<AdminApplicationModel> getApplications() {
        return applicationRepository.findAllForAdmin();
    }

    public List<AdminScholarshipModel> getScholarships() {
        return scholarshipRepository.findAllForAdmin();
    }

    public void saveDecision(AdminApplicationModel application, String status, String feedback) {
        if (application == null) throw new IllegalArgumentException("Select an application to review.");
        if (!APPLICATION_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Select a valid application status.");
        }
        if ("Approved".equals(status)) {
            for (AdminApplicationModel other : getApplications()) {
                if (other.id != application.id
                        && other.registrationNumber.equalsIgnoreCase(application.registrationNumber)
                        && "Approved".equals(other.status)) {
                    throw new IllegalArgumentException("This student already has an approved award: "
                            + other.scholarshipTitle + " (" + other.trackingId + ").");
                }
            }
        }
        applicationRepository.saveFeedback(application.registrationNumber,
                application.trackingId, status, feedback == null ? "" : feedback.trim());
    }

    public void saveScholarship(ScholarshipModel scholarship) {
        if (scholarship == null) throw new IllegalArgumentException("Scholarship details are required.");
        if (scholarship.title == null || scholarship.title.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a scholarship title.");
        }
        if (scholarship.title.trim().length() > 150) {
            throw new IllegalArgumentException("Title must be 150 characters or fewer.");
        }
        if (!"Need".equals(scholarship.category) && !"Merit".equals(scholarship.category)) {
            throw new IllegalArgumentException("Select Need or Merit as the category.");
        }
        if (!Set.of("BS", "MS/MPhil", "PhD").contains(scholarship.program)) {
            throw new IllegalArgumentException("Select a valid academic program.");
        }
        if (scholarship.description == null || scholarship.description.trim().isEmpty()
                || scholarship.eligibility == null || scholarship.eligibility.trim().isEmpty()) {
            throw new IllegalArgumentException("Description and eligibility criteria are required.");
        }
        if (!Double.isFinite(scholarship.amount) || scholarship.amount < 0) {
            throw new IllegalArgumentException("Enter a non-negative award amount.");
        }
        if (scholarship.openingDate == null || scholarship.deadline == null) {
            throw new IllegalArgumentException("Select both an opening date and a deadline.");
        }
        if (scholarship.deadline.isBefore(scholarship.openingDate)) {
            throw new IllegalArgumentException("Deadline cannot be earlier than the opening date.");
        }

        ScholarshipModel normalized = new ScholarshipModel(scholarship.id,
                scholarship.title.trim(), scholarship.category, scholarship.program,
                scholarship.description.trim(), scholarship.eligibility.trim(),
                scholarship.amount, scholarship.openingDate, scholarship.deadline);
        scholarshipRepository.saveForAdmin(normalized);
    }

    public static boolean isOpen(ScholarshipModel scholarship) {
        LocalDate today = LocalDate.now();
        return (scholarship.openingDate == null || !scholarship.openingDate.isAfter(today))
                && scholarship.deadline != null && !scholarship.deadline.isBefore(today);
    }
}