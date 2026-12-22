package controller;

import repository.UserRepository;

public class SignupController {
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_EMAIL_LENGTH = 50;
    private static final int MAX_REGISTRATION_LENGTH = 25;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final String REGISTRATION_PATTERN = "^[A-Za-z0-9/-]+$";

    private final UserRepository userRepository;

    public SignupController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SignupResult signup(String nameInput, String emailInput, String registrationInput,
            String password, String confirmation) {
        String name = nameInput == null ? "" : nameInput.trim();
        String email = LoginController.normalizeEmail(emailInput);
        String registrationNumber = registrationInput == null ? "" : registrationInput.trim();

        String validationError = validate(name, email, registrationNumber, password, confirmation);
        if (validationError != null) return SignupResult.failure(validationError);

        try {
            if (!userRepository.createStudent(name, email, password, registrationNumber)) {
                return SignupResult.failure(
                        "An account with this email or registration number already exists.");
            }
            return SignupResult.success("Account created. You can now log in.");
        } catch (IllegalStateException exception) {
            return SignupResult.failure(exception.getMessage());
        }
    }

    public boolean isInitialAdminSetupAvailable() {
        return !userRepository.hasAdminAccount();
    }

    public SignupResult setupInitialAdmin(String nameInput, String emailInput,
            String registrationInput, String password, String confirmation) {
        String name = nameInput == null ? "" : nameInput.trim();
        String email = LoginController.normalizeEmail(emailInput);
        String registrationNumber = registrationInput == null ? "" : registrationInput.trim();
        String validationError = validate(name, email, registrationNumber, password, confirmation);
        if (validationError != null) return SignupResult.failure(validationError);

        try {
            if (!userRepository.createInitialAdmin(name, email, password, registrationNumber)) {
                return SignupResult.failure(
                        "An administrator already exists or this email/ID is already in use.");
            }
            return SignupResult.success("Administrator account created. Sign in as Admin.");
        } catch (IllegalStateException exception) {
            return SignupResult.failure(exception.getMessage());
        }
    }

    private String validate(String name, String email, String registrationNumber,
            String password, String confirmation) {
        if (name.isEmpty()) return "Please enter your full name.";
        if (name.length() > MAX_NAME_LENGTH || containsControlCharacter(name)) {
            return "Name must be 50 characters or fewer.";
        }
        if (email.isEmpty()) return "Please enter your email address.";
        if (email.length() > MAX_EMAIL_LENGTH || !LoginController.isValidEmail(email)) {
            return "Use a university email ending in .qau.edu.pk (maximum 50 characters).";
        }
        if (registrationNumber.isEmpty()) return "Please enter your registration number or staff ID.";
        if (registrationNumber.length() > MAX_REGISTRATION_LENGTH
                || !registrationNumber.matches(REGISTRATION_PATTERN)) {
            return "Registration number may contain letters, numbers, /, or - (maximum 25 characters).";
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least 8 characters long.";
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return "Password must be 128 characters or fewer.";
        }
        if (!password.equals(confirmation)) return "Passwords do not match.";
        return null;
    }

    private boolean containsControlCharacter(String value) {
        for (int index = 0; index < value.length(); index++) {
            if (Character.isISOControl(value.charAt(index))) return true;
        }
        return false;
    }

    public static final class SignupResult {
        public final boolean succeeded;
        public final String message;

        private SignupResult(boolean succeeded, String message) {
            this.succeeded = succeeded;
            this.message = message;
        }

        private static SignupResult success(String message) {
            return new SignupResult(true, message);
        }

        private static SignupResult failure(String message) {
            return new SignupResult(false, message);
        }
    }
}