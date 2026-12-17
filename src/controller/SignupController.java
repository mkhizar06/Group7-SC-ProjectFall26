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

        if (name.isEmpty()) return SignupResult.failure("Please enter your full name.");
        if (name.length() > MAX_NAME_LENGTH || containsControlCharacter(name)) {
            return SignupResult.failure("Name must be 50 characters or fewer.");
        }
        if (email.isEmpty()) return SignupResult.failure("Please enter your email address.");
        if (email.length() > MAX_EMAIL_LENGTH || !LoginController.isValidEmail(email)) {
            return SignupResult.failure("Please enter a valid email address (maximum 50 characters).");
        }
        if (registrationNumber.isEmpty()) {
            return SignupResult.failure("Please enter your registration number.");
        }
        if (registrationNumber.length() > MAX_REGISTRATION_LENGTH
                || !registrationNumber.matches(REGISTRATION_PATTERN)) {
            return SignupResult.failure(
                    "Registration number may contain letters, numbers, /, or - (maximum 25 characters).");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return SignupResult.failure("Password must be at least 8 characters long.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return SignupResult.failure("Password must be 128 characters or fewer.");
        }
        if (!password.equals(confirmation)) {
            return SignupResult.failure("Passwords do not match.");
        }

        try {
            if (!userRepository.createStudent(name, email, password, registrationNumber)) {
                return SignupResult.failure("An account with this email already exists.");
            }
            return SignupResult.success("Account created. You can now log in.");
        } catch (IllegalStateException exception) {
            return SignupResult.failure(exception.getMessage());
        }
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