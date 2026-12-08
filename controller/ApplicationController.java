package controller;

import model.ScholarshipApplication;
import repository.EmailDomainRepository;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class ApplicationController {
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@(?=.{1,253}$)(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$";

    private final EmailDomainRepository emailDomainRepository;

    public ApplicationController() {
        this(new EmailDomainRepository());
    }

    public ApplicationController(EmailDomainRepository emailDomainRepository) {
        this.emailDomainRepository = emailDomainRepository;
    }

    public String submit(ScholarshipApplication application) {
        Objects.requireNonNull(application, "application");
        return String.format("SCH-%04d", ThreadLocalRandom.current().nextInt(1000, 10000));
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