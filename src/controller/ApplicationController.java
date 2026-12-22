package controller;

import model.ScholarshipApplicationModel;
import repository.EmailDomainRepository;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipApplicationDraftRepository;
import model.ApplicationFeedbackModel;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class ApplicationController {
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@(?=.{1,253}$)(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$";

    private final EmailDomainRepository emailDomainRepository;
    private final ScholarshipApplicationDraftRepository draftRepository;
    private final ScholarshipApplicationRepository applicationRepository;

    public ApplicationController() {
        this(new EmailDomainRepository(), new ScholarshipApplicationDraftRepository(),
            new ScholarshipApplicationRepository());
    }

    public ApplicationController(EmailDomainRepository emailDomainRepository) {
        this(emailDomainRepository, new ScholarshipApplicationDraftRepository(),
            new ScholarshipApplicationRepository());
    }

    public ApplicationController(EmailDomainRepository emailDomainRepository,
                                 ScholarshipApplicationDraftRepository draftRepository) {
        this(emailDomainRepository, draftRepository, new ScholarshipApplicationRepository());
    }

    public ApplicationController(EmailDomainRepository emailDomainRepository,
                                 ScholarshipApplicationDraftRepository draftRepository,
                                 ScholarshipApplicationRepository applicationRepository) {
        this.emailDomainRepository = emailDomainRepository;
        this.draftRepository = draftRepository;
        this.applicationRepository = applicationRepository;
    }

    public void saveDraft(ScholarshipApplicationModel application) {
        Objects.requireNonNull(application, "application");
        draftRepository.save(application);
    }

    public ScholarshipApplicationModel loadDraft(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) return null;
        return draftRepository.load(registrationNumber);
    }

    public void deleteDraft(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.trim().isEmpty()) return;
        draftRepository.delete(registrationNumber);
    }

    public String submit(ScholarshipApplicationModel application) {
        Objects.requireNonNull(application, "application");
        for (ApplicationFeedbackModel existing : applicationRepository.findByStudent(application.registrationNumber)) {
            if ("Approved".equalsIgnoreCase(existing.status)) {
                throw new IllegalStateException(
                        "You already have an approved scholarship award ("
                                + existing.scholarshipTitle + " - " + existing.trackingId + ").");
            }
            if (existing.scholarshipTitle != null
                    && existing.scholarshipTitle.equalsIgnoreCase(application.scholarshipTitle)) {
                throw new IllegalStateException(
                        "You have already submitted an application for "
                                + application.scholarshipTitle + " (" + existing.trackingId + ").");
            }
        }

        int maxAttempts = 5;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String trackingId = String.format("SCH-%04d", ThreadLocalRandom.current().nextInt(1000, 10000));
            try {
                applicationRepository.saveSubmission(application.registrationNumber, application, trackingId);
                return trackingId;
            } catch (IllegalStateException exception) {
                boolean isIntegrityCollision = exception.getCause() instanceof java.sql.SQLIntegrityConstraintViolationException;
                if (!isIntegrityCollision || attempt == maxAttempts) {
                    throw exception;
                }
            }
        }
        throw new IllegalStateException("Could not generate a unique tracking ID.");
    }

    public java.util.List<ApplicationFeedbackModel> getSubmissions(String registrationNumber) {
        return applicationRepository.findByStudent(registrationNumber);
    }

    public void saveFeedback(String registrationNumber, String trackingId, String status, String feedback) {
        applicationRepository.saveFeedback(registrationNumber, trackingId, status, feedback);
    }

    public static boolean isValidEmailSyntax(String value) {
        return value.matches(EMAIL_PATTERN);
    }

    public boolean emailDomainExists(String domain) {
        return emailDomainRepository.exists(domain);
    }

    public static boolean isValidPhone(String value) {
        String normalized = value.replaceAll("[\\s()-]", "");
        return normalized.matches("(?:03[0-9]{9}|\\+923[0-9]{9}|00923[0-9]{9})");
    }

    public static boolean isValidCgpa(String value) {
        try {
            double cgpa = Double.parseDouble(value);
            return Double.isFinite(cgpa) && cgpa >= 0 && cgpa <= 4.0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}